package app.bin0culars.extension.reddit.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import app.bin0culars.extension.reddit.settings.BinocularsMods.DialogState;
import app.bin0culars.extension.reddit.settings.BinocularsMods.SettingEntry;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.common.internal.CommonComponentRegistrar;
import com.google.mlkit.common.sdkinternal.MlKitContext;
import com.google.mlkit.genai.common.DownloadCallback;
import com.google.mlkit.genai.common.FeatureStatus;
import com.google.mlkit.genai.common.GenAiException;
import com.google.mlkit.genai.prompt.Candidate;
import com.google.mlkit.genai.prompt.GenerateContentRequest;
import com.google.mlkit.genai.prompt.GenerateContentResponse;
import com.google.mlkit.genai.prompt.Generation;
import com.google.mlkit.genai.prompt.GenerativeModel;
import com.google.mlkit.genai.prompt.TextPart;
import com.google.mlkit.genai.prompt.java.GenerativeModelFutures;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Executor;

final class SettingsAssistant {

    private static final String PREF_LAST_STATUS = "assistant_last_status";
    private static final String PREF_GUIDE_DISMISSED = "assistant_guide_dismissed";
    private static final String PREF_DOWNLOAD_DECLINED = "assistant_download_declined";
    private static final String PREF_DOWNLOAD_FAILURES = "assistant_download_failures";
    private static final String PREF_LAST_DOWNLOAD_FAILURE = "assistant_last_download_failure";
    private static final int MAX_QUICK_DOWNLOAD_RETRIES = 3;
    private static final long DOWNLOAD_RETRY_INTERVAL_MS = 24 * 60 * 60 * 1000L;
    private static final float LOCAL_SEARCH_MIN_SCORE = 0.68f;
    private static final float LOCAL_SEARCH_GOOD_SCORE = 0.77f;
    private static final int LOCAL_SEARCH_MORE_RESULTS = 5;
    private static final String STATUS_AVAILABLE = "available";
    private static final String STATUS_DOWNLOADABLE = "downloadable";
    private static final String STATUS_DOWNLOADING = "downloading";
    private static final String STATUS_UNAVAILABLE = "unavailable";
    private static final long TYPING_DELAY_MS = 250L;
    private static final int MIN_TYPING_AI_WORDS = 2;

    static final String REPO_URL = "https://github.com/bin0culars/bin0culars-patches";
    private static final String GITHUB_NEW_ISSUE_URL = REPO_URL + "/issues/new";
    private static final String ISSUE_TEMPLATE = "feature_request.yml";
    private static final String ISSUE_TITLE_PREFIX = "feat(reddit): ";
    private static final int MAX_TITLE_LENGTH = 80;
    private static final int MAX_RESULTS = 5;
    private static final int MAX_BUILTIN_RESULTS = 3;
    private static final int MAX_STEP1_PAGES = 4;
    private static final int MAX_DETAIL_CHARS = 10000;
    private static final int MAX_QUIP_LENGTH = 120;
    private static final int MAX_RECENT_QUIPS = 5;
    private static final float STEADY_TEMPERATURE = 0.2f;
    private static final float QUIP_TEMPERATURE = 1.0f;
    private static final int QUIP_TOP_K = 64;
    private static final int QUIP_MAX_OUTPUT_TOKENS = 48;
    private static final Random QUIP_RANDOM = new Random();

    private static final String[] REJECTED_QUIP_PHRASES = {
            "setting", "scope", "only help", "can only", "can't help", "cannot help", "unable to"
    };

    private static final String[] EXAMPLE_QUIPS = {
            "I'd love to, but I have no legs and frankly no leash.",
            "My mechanical skills peak at toggling switches. Your engine deserves better.",
            "Your teacher would spot my writing instantly. Too many toggles.",
            "You're asking a settings screen for comedy. That's the joke."
    };

    private static final String[] APP_WORDS = {
            "reddit", "app", "post", "feed", "comment", "reply", "subreddit",
            "community", "sub", "video", "image", "gallery", "media", "photo",
            "gif", "bar", "button", "tab", "menu", "page", "screen", "setting",
            "theme", "colour", "color", "dark", "light", "font", "text",
            "notification", "inbox", "message", "chat", "ad", "promoted", "nsfw",
            "spoiler", "award", "vote", "upvote", "downvote", "share", "link",
            "search", "profile", "account", "karma", "scroll", "swipe", "layout",
            "ui", "look", "icon", "avatar", "flair", "mod", "moderator", "sidebar",
            "home", "popular", "saved", "history"
    };

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "and", "for", "with", "make", "want", "turn",
            "how", "can", "that", "this", "from", "into", "when", "what",
            "reddit", "app", "apps", "setting", "settings", "option", "options",
            "mod", "mods", "please", "like", "just", "more", "less", "some"
    ));

    private static final Set<String> GENERIC_WORDS = new HashSet<>(Arrays.asList(
            "home", "button", "bar", "post", "feed", "search",
            "inbox", "page", "tab", "screen"
    ));

    private static final Set<String> BUILTIN_FILLER_WORDS = new HashSet<>(Arrays.asList(
            "change", "set", "switch", "use", "show", "stop", "get", "add", "remove",
            "enable", "disable", "off", "on", "see", "find", "where", "edit", "update",
            "adjust", "let", "allow", "put", "my", "me",
            "hide", "turn off", "get rid"
    ));

    private static final Set<String> ARRANGE_TRIGGERS = new HashSet<>(Arrays.asList(
            "move", "put", "place", "between", "next", "beside", "reorder",
            "rearrange", "order", "arrange", "position", "swap", "left", "right"
    ));

    private static final String[] ARRANGE_MATCHES = {
            "reorder", "order", "position", "move", "drag", "arrange"
    };

    private static final String[] LOOK_APPEARANCE_GROUP = {
            "ui", "interface", "look", "looks", "appearance", "theme", "style",
            "design", "customise", "customize", "personalise", "personalize",
            "layout", "colour", "color"
    };

    // Excluded from embedding synonyms so video settings aren't all treated as autoplay settings.
    private static final String[] AUTOPLAY_GROUP = {
            "autoplay", "auto play", "plays automatically", "playback", "video", "videos"
    };

    private static final String[][] CONCEPT_GROUPS = {
            {"transparent", "transparency", "see through", "seethrough", "translucent", "clear", "opacity", "opaque", "solid"},
            {"bottom bar", "toolbar", "tab bar", "navbar", "nav", "navigation", "dock", "navigation bar"},
            AUTOPLAY_GROUP,
            {"blur", "blurry", "frosted", "glass"},
            {"hide", "remove", "disable", "turn off", "get rid"},
            {"bigger", "larger", "smaller", "size", "height", "width", "font", "text size"},
            {"dark", "night", "theme", "colour", "color", "colours", "colors"},
            {"grid", "columns", "tablet", "landscape"},
            {"share", "sharing", "link", "links", "domain"},
            {"comment", "comments", "reply", "replies"},
            LOOK_APPEARANCE_GROUP
    };

    private static final Map<String, String[]> CONCEPT_LOOKUP = buildConceptLookup();

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static GenerativeModel generativeModel;
    private static GenerativeModelFutures modelFutures;
    private static boolean mlKitInitialized;
    private static boolean downloadInProgress;
    private static int lastDownloadPercent = -1;
    private static boolean modelReady;
    private static boolean modelUnavailable;
    private static int activeRequestId;
    private static Runnable pendingSearchRun;
    private static int geminiCallSeq;
    private static int inFlightGeminiCallId;
    private static AssistantUi pendingGeminiUi;
    private static String pendingGeminiQuery;
    private static int pendingGeminiReqId;
    private static AssistantUi currentUi;
    private static String lastQuery;
    private static List<MatchResult> lastResults;
    private static List<MatchResult> lastMoreResults;
    private static List<BuiltInResult> lastBuiltInResults;
    private static final List<String> recentQuips = new ArrayList<>();
    private static String lastOffTopicQuip;
    private static String downloadError;

    private SettingsAssistant() {
    }

    static final class ReturnState {
        final String query;
        final List<MatchResult> results;
        final List<MatchResult> moreResults;
        final List<BuiltInResult> builtInResults;
        final String offTopicQuip;

        ReturnState(
                String query,
                List<MatchResult> results,
                List<MatchResult> moreResults,
                List<BuiltInResult> builtInResults,
                String offTopicQuip) {
            this.query = query;
            this.results = results;
            this.moreResults = moreResults;
            this.builtInResults = builtInResults;
            this.offTopicQuip = offTopicQuip;
        }
    }

    private static final class AssistantUi {
        final DialogState state;
        final TextView statusView;
        final ProgressBar progressBar;
        Button guideDownloadButton;

        AssistantUi(
                DialogState state,
                TextView statusView,
                ProgressBar progressBar) {
            this.state = state;
            this.statusView = statusView;
            this.progressBar = progressBar;
        }

        boolean isActive() {
            return currentUi == this
                    && state.searching
                    && isEnabled(state.context)
                    && state.dialog != null
                    && state.dialog.isShowing();
        }
    }

    private static final class MatchResult {
        final SettingEntry entry;
        final String reason;

        MatchResult(SettingEntry entry, String reason) {
            this.entry = entry;
            this.reason = reason;
        }
    }

    private static final class BuiltInResult {
        final BuiltInSettings.Entry entry;
        final String reason;

        BuiltInResult(BuiltInSettings.Entry entry, String reason) {
            this.entry = entry;
            this.reason = reason;
        }
    }

    private static final class BuiltInCandidate {
        final BuiltInSettings.Entry entry;
        final int score;

        BuiltInCandidate(BuiltInSettings.Entry entry, int score) {
            this.entry = entry;
            this.score = score;
        }
    }

    private static final class ModelReply {
        final List<MatchResult> mods;
        final List<BuiltInResult> builtIns;

        ModelReply(List<MatchResult> mods, List<BuiltInResult> builtIns) {
            this.mods = mods;
            this.builtIns = builtIns;
        }
    }

    private static final class QueryConcept {
        final String displayTerm;
        final String[] matchTerms;
        final boolean isGroup;
        final boolean isArrange;
        final boolean isGeneric;

        QueryConcept(
                String displayTerm,
                String[] matchTerms,
                boolean isGroup,
                boolean isArrange,
                boolean isGeneric) {
            this.displayTerm = displayTerm;
            this.matchTerms = matchTerms;
            this.isGroup = isGroup;
            this.isArrange = isArrange;
            this.isGeneric = isGeneric;
        }
    }

    private static final class KeywordCandidate {
        final SettingEntry entry;
        final int score;
        final String matchedTerms;
        final boolean onlyGeneric;

        KeywordCandidate(
                SettingEntry entry, int score, String matchedTerms, boolean onlyGeneric) {
            this.entry = entry;
            this.score = score;
            this.matchedTerms = matchedTerms;
            this.onlyGeneric = onlyGeneric;
        }
    }

    static final class SparkleDrawable extends Drawable {
        private static final int[] GRADIENT_COLORS = {0xFF4285F4, 0xFF9B72CB, 0xFFD96570};

        private final int[] gradientColors;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        SparkleDrawable() {
            this(GRADIENT_COLORS);
        }

        SparkleDrawable(int... gradientColors) {
            this.gradientColors = gradientColors;
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            float w = bounds.width();
            float h = bounds.height();
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float r = Math.min(w, h) * 0.5f;

            path.reset();
            path.moveTo(cx, cy - r);
            path.quadTo(cx, cy, cx + r, cy);
            path.quadTo(cx, cy, cx, cy + r);
            path.quadTo(cx, cy, cx - r, cy);
            path.quadTo(cx, cy, cx, cy - r);
            path.close();

            paint.setShader(new LinearGradient(
                    bounds.left, bounds.top,
                    bounds.right, bounds.bottom,
                    gradientColors, null, Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static boolean isEnabled(Context context) {
        return !BinocularsMods.getString(context, "bin0culars_assistant_enabled").isEmpty()
                && BinocularsMods.isEnabled("settings_assistant");
    }

    static boolean isGuideDismissed() {
        if (!BinocularsMods.getStoredBoolean(PREF_GUIDE_DISMISSED, false)) {
            return false;
        }
        AssistantUi ui = currentUi;
        if (ui == null || !ui.isActive()) {
            return true;
        }
        Context context = ui.state.context;
        if (!modelUnavailable || !AssistantLocalModel.isSupported()) {
            return true;
        }
        return !shouldShowDownloadButton(context)
                && !AssistantLocalModel.isDownloading()
                && !AssistantLocalModel.isSearchPreparing()
                && AssistantLocalModel.getSearchPreparePercent() < 0;
    }

    static View buildGuideCard(DialogState state) {
        Context context = state.context;
        LinearLayout card = new LinearLayout(context);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        int sideMargin = BinocularsMods.dp(context, 16);
        int verticalMargin = BinocularsMods.dp(context, 8);
        cardParams.setMargins(sideMargin, verticalMargin, sideMargin, verticalMargin);
        card.setLayoutParams(cardParams);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPaddingRelative(
                BinocularsMods.dp(context, 14),
                BinocularsMods.dp(context, 12),
                BinocularsMods.dp(context, 4),
                BinocularsMods.dp(context, 12));
        card.setBackground(buildTintedBackground(state, 16f, 26));

        int iconSize = BinocularsMods.dp(context, 24);
        ImageView sparkle = new ImageView(context);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconParams.setMarginEnd(BinocularsMods.dp(context, 12));
        sparkle.setLayoutParams(iconParams);
        sparkle.setScaleType(ImageView.ScaleType.FIT_CENTER);
        sparkle.setImageDrawable(new SparkleDrawable());
        card.addView(sparkle);

        LinearLayout textContainer = new LinearLayout(context);
        textContainer.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        ));
        textContainer.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(context);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        titleView.setText(BinocularsMods.getString(context, "bin0culars_ai_search_guide_title"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        if (state.textColorPrimary != 0) {
            titleView.setTextColor(state.textColorPrimary);
        }
        textContainer.addView(titleView);

        TextView bodyView = new TextView(context);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bodyParams.topMargin = BinocularsMods.dp(context, 2);
        bodyView.setLayoutParams(bodyParams);
        String lastStatus = BinocularsMods.getStoredString(PREF_LAST_STATUS, "");
        boolean hasGemini = STATUS_AVAILABLE.equals(lastStatus)
                || STATUS_DOWNLOADABLE.equals(lastStatus)
                || STATUS_DOWNLOADING.equals(lastStatus);
        String bodyKey = hasGemini
                ? "bin0culars_ai_search_guide_gemini"
                : "bin0culars_ai_search_guide_search";
        bodyView.setText(BinocularsMods.getString(context, bodyKey));
        bodyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        if (state.textColorSecondary != 0) {
            bodyView.setTextColor(state.textColorSecondary);
        }
        textContainer.addView(bodyView);

        Button downloadButton = new Button(context, null, android.R.attr.borderlessButtonStyle);
        LinearLayout.LayoutParams downloadParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        downloadParams.topMargin = BinocularsMods.dp(context, 4);
        downloadButton.setLayoutParams(downloadParams);
        downloadButton.setAllCaps(false);
        downloadButton.setMinimumHeight(0);
        downloadButton.setMinimumWidth(0);
        downloadButton.setPaddingRelative(
                0, BinocularsMods.dp(context, 4), BinocularsMods.dp(context, 8), BinocularsMods.dp(context, 4));
        downloadButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        if (state.colorAccent != 0) {
            downloadButton.setTextColor(state.colorAccent);
        } else if (state.textColorPrimary != 0) {
            downloadButton.setTextColor(state.textColorPrimary);
        }
        downloadButton.setOnClickListener(v -> showDownloadDialog(state.context));
        updateGuideButtonView(context, downloadButton);
        textContainer.addView(downloadButton);
        if (currentUi != null && currentUi.state == state) {
            currentUi.guideDownloadButton = downloadButton;
        }

        card.addView(textContainer);

        int closeSize = BinocularsMods.dp(context, 48);
        int closePad = BinocularsMods.dp(context, 14);
        ImageButton closeButton = new ImageButton(context);
        closeButton.setLayoutParams(new LinearLayout.LayoutParams(closeSize, closeSize));
        closeButton.setContentDescription(
                BinocularsMods.getString(context, "bin0culars_ai_search_guide_close"));
        closeButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        closeButton.setPadding(closePad, closePad, closePad, closePad);
        int closeResId = BinocularsMods.appDrawable(context, "icon_close");
        closeButton.setImageResource(
                closeResId != 0 ? closeResId : android.R.drawable.ic_menu_close_clear_cancel);
        int closeTint = state.textColorSecondary != 0
                ? state.textColorSecondary : state.textColorPrimary;
        if (closeTint != 0) {
            closeButton.setColorFilter(closeTint);
        }
        BinocularsMods.applySelectableBackground(
                context, closeButton, android.R.attr.selectableItemBackgroundBorderless);
        closeButton.setOnClickListener(v -> {
            BinocularsMods.putStoredBoolean(PREF_GUIDE_DISMISSED, true);
            ViewParent parent = card.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(card);
            }
        });
        card.addView(closeButton);
        return card;
    }

    static ReturnState captureReturnState() {
        if (lastQuery == null
                || (lastResults == null && lastBuiltInResults == null && lastOffTopicQuip == null)) {
            return null;
        }
        return new ReturnState(
                lastQuery,
                lastResults != null ? lastResults : Collections.emptyList(),
                lastMoreResults,
                lastBuiltInResults != null ? lastBuiltInResults : Collections.emptyList(),
                lastOffTopicQuip);
    }

    static void restoreReturnState(ReturnState saved) {
        if (saved == null) {
            clearLastResults();
            return;
        }
        lastQuery = saved.query;
        lastResults = new ArrayList<>(saved.results);
        lastMoreResults = saved.moreResults != null
                ? new ArrayList<>(saved.moreResults) : Collections.emptyList();
        lastBuiltInResults = saved.builtInResults != null
                ? new ArrayList<>(saved.builtInResults) : Collections.emptyList();
        lastOffTopicQuip = saved.offTopicQuip;
    }

    static void clearLastResults() {
        lastQuery = null;
        lastResults = null;
        lastMoreResults = null;
        lastBuiltInResults = null;
        lastOffTopicQuip = null;
    }

    static boolean hasResultsFor(String trimmedQuery) {
        return trimmedQuery != null
                && !trimmedQuery.isEmpty()
                && trimmedQuery.equals(lastQuery)
                && (lastOffTopicQuip != null || lastResults != null || lastBuiltInResults != null);
    }

    static void attachSearch(DialogState state) {
        if (!isEnabled(state.context)) {
            currentUi = null;
            hideSearchStatusViews(state);
            return;
        }
        AssistantUi ui = new AssistantUi(state, state.aiStatusView, state.aiProgressBar);
        currentUi = ui;
        if (state.aiProgressBar != null) {
            state.aiProgressBar.setVisibility(View.GONE);
        }
        if (modelUnavailable) {
            showUnavailable(ui);
            prepareLocalSearch(state.context);
            refreshLocalUi(ui);
        } else if (!modelReady) {
            if (state.aiStatusView != null) {
                state.aiStatusView.setVisibility(View.GONE);
            }
            checkModelStatus(ui);
        } else if (state.aiStatusView != null) {
            state.aiStatusView.setVisibility(View.GONE);
        }
    }

    static void detachSearch(DialogState state) {
        cancelPendingRun();
        activeRequestId++;
        clearPendingGemini();
        downloadError = null;
        currentUi = null;
        hideSearchStatusViews(state);
    }

    static void onSearchQueryChanged(DialogState state, String rawQuery) {
        cancelPendingRun();
        activeRequestId++;
        clearPendingGemini();
        clearLastResults();
        if (rawQuery != null && !rawQuery.trim().isEmpty()) {
            downloadError = null;
        }
        if (state.aiProgressBar != null) {
            state.aiProgressBar.setVisibility(View.GONE);
        }
        AssistantUi ui = currentUi;
        if (ui != null) {
            hideLookingStatus(ui);
            updateLocalStatus(ui);
        }
        if (!isEnabled(state.context)) {
            return;
        }
        String trimmed = rawQuery != null ? rawQuery.trim() : "";
        if (countWords(trimmed) < MIN_TYPING_AI_WORDS) {
            return;
        }
        if (ui == null || ui.state != state) {
            attachSearch(state);
            ui = currentUi;
        }
        if (ui == null || !ui.isActive()) {
            return;
        }
        final int reqId = activeRequestId;
        final AssistantUi targetUi = ui;
        Runnable task = () -> {
            pendingSearchRun = null;
            if (reqId != activeRequestId || !targetUi.isActive()) {
                return;
            }
            if (!trimmed.equals(currentTrimmedQuery(state))) {
                return;
            }
            runSearch(targetUi, trimmed, reqId);
        };
        pendingSearchRun = task;
        MAIN_HANDLER.postDelayed(task, TYPING_DELAY_MS);
    }

    static void submitSearch(DialogState state, String rawQuery) {
        if (!isEnabled(state.context)) {
            return;
        }
        String query = rawQuery != null ? rawQuery.trim() : "";
        if (query.isEmpty()) {
            return;
        }
        cancelPendingRun();
        clearPendingGemini();
        if (currentUi == null || currentUi.state != state) {
            attachSearch(state);
        }
        AssistantUi ui = currentUi;
        if (ui == null || !ui.isActive()) {
            return;
        }
        hideLookingStatus(ui);
        runSearch(ui, query, ++activeRequestId);
    }

    private static void runSearch(AssistantUi ui, String query, int reqId) {
        if (modelReady && !modelUnavailable && modelFutures != null) {
            setLoading(ui, true);
            if (inFlightGeminiCallId != 0) {
                pendingGeminiUi = ui;
                pendingGeminiQuery = query;
                pendingGeminiReqId = reqId;
                return;
            }
            runModelQuery(ui, query, reqId);
        } else if (modelUnavailable && AssistantLocalModel.isSearchReady()) {
            runLocalSearch(ui, query, reqId);
        } else {
            renderKeywordResults(ui, query, reqId, false);
        }
    }

    static void onToggleChanged(DialogState state) {
        if (!isEnabled(state.context)) {
            boolean showDeletePrompt = AssistantLocalModel.isModelInstalled(state.context);
            detachSearch(state);
            clearLastResults();
            AssistantLocalModel.cancelDownload();
            AssistantLocalModel.resetSearch();
            AssistantLocalModel.closeEngine();
            if (showDeletePrompt) {
                showDeleteDialog(state.context);
            }
        } else {
            BinocularsMods.putStoredBoolean(PREF_DOWNLOAD_DECLINED, false);
            if (state.searching) {
                attachSearch(state);
            }
        }
    }

    private static void cancelPendingRun() {
        if (pendingSearchRun != null) {
            MAIN_HANDLER.removeCallbacks(pendingSearchRun);
            pendingSearchRun = null;
        }
    }

    private static void clearPendingGemini() {
        pendingGeminiUi = null;
        pendingGeminiQuery = null;
        pendingGeminiReqId = 0;
    }

    private static void runPendingGemini() {
        if (inFlightGeminiCallId != 0) {
            return;
        }
        AssistantUi ui = pendingGeminiUi;
        String query = pendingGeminiQuery;
        int reqId = pendingGeminiReqId;
        clearPendingGemini();
        if (ui == null || query == null) {
            return;
        }
        if (reqId != activeRequestId || !ui.isActive()) {
            return;
        }
        if (!query.equals(currentTrimmedQuery(ui.state))) {
            setLoading(ui, false);
            return;
        }
        runSearch(ui, query, reqId);
    }

    private static int countWords(String trimmed) {
        if (trimmed.isEmpty()) {
            return 0;
        }
        return trimmed.split("\\s+").length;
    }

    private static String currentTrimmedQuery(DialogState state) {
        if (state.searchInput == null || state.searchInput.getText() == null) {
            return "";
        }
        return state.searchInput.getText().toString().trim();
    }

    private static void hideSearchStatusViews(DialogState state) {
        if (state.aiStatusView != null) {
            state.aiStatusView.setVisibility(View.GONE);
        }
        if (state.aiProgressBar != null) {
            state.aiProgressBar.setVisibility(View.GONE);
        }
    }

    static void onDialogDismissed() {
        cancelPendingRun();
        activeRequestId++;
        clearPendingGemini();
        inFlightGeminiCallId = 0;
        downloadError = null;
        currentUi = null;
        clearLastResults();
        downloadInProgress = false;
        lastDownloadPercent = -1;
        modelReady = false;
        modelUnavailable = false;
        closeQuietly();
        AssistantLocalModel.resetSearch();
        AssistantLocalModel.closeEngine();
    }

    private static void closeQuietly() {
        modelFutures = null;
        GenerativeModel model = generativeModel;
        generativeModel = null;
        if (model != null) {
            try {
                model.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void ensureModel(Context context) {
        if (!mlKitInitialized) {
            MlKitContext.initializeIfNeeded(
                    context.getApplicationContext(),
                    Collections.singletonList(new CommonComponentRegistrar()));
            mlKitInitialized = true;
        }
        if (modelFutures == null) {
            generativeModel = Generation.INSTANCE.getClient();
            modelFutures = GenerativeModelFutures.from(generativeModel);
        }
    }

    private static void checkModelStatus(AssistantUi ui) {
        DialogState state = ui.state;
        try {
            ensureModel(state.context);
            ListenableFuture<Integer> statusFuture = modelFutures.checkStatus();
            statusFuture.addListener(() -> {
                if (state.dialog == null || !state.dialog.isShowing()) {
                    return;
                }
                int status;
                try {
                    Integer value = statusFuture.get();
                    status = value != null ? value : FeatureStatus.UNAVAILABLE;
                } catch (Throwable ignored) {
                    onModelUnavailable(ui);
                    return;
                }
                if (status == FeatureStatus.AVAILABLE) {
                    BinocularsMods.putStoredString(PREF_LAST_STATUS, STATUS_AVAILABLE);
                    modelReady = true;
                    downloadInProgress = false;
                    if (ui.isActive()) {
                        ui.statusView.setVisibility(View.GONE);
                    }
                } else if (status == FeatureStatus.DOWNLOADABLE) {
                    BinocularsMods.putStoredString(PREF_LAST_STATUS, STATUS_DOWNLOADABLE);
                    modelReady = false;
                    if (ui.isActive()) {
                        showStatusText(ui, BinocularsMods.getString(
                                state.context, "bin0culars_assistant_downloading_starting"));
                    }
                    startDownload(state.context);
                } else if (status == FeatureStatus.DOWNLOADING) {
                    BinocularsMods.putStoredString(PREF_LAST_STATUS, STATUS_DOWNLOADING);
                    modelReady = false;
                    if (ui.isActive()) {
                        String msg = lastDownloadPercent >= 0
                                ? formatDownloadProgress(state.context, lastDownloadPercent)
                                : BinocularsMods.getString(
                                        state.context, "bin0culars_assistant_downloading_starting");
                        showStatusText(ui, msg);
                    }
                } else {
                    onModelUnavailable(ui);
                }
            }, mainExecutor(state.context));
        } catch (Throwable ignored) {
            onModelUnavailable(ui);
        }
    }

    private static void startDownload(Context context) {
        if (downloadInProgress || modelFutures == null) {
            return;
        }
        downloadInProgress = true;
        Context appContext = context.getApplicationContext();
        final long[] totalBytes = {0L};
        try {
            modelFutures.download(new DownloadCallback() {
                @Override
                public void onDownloadStarted(long bytesToDownload) {
                    totalBytes[0] = bytesToDownload;
                    if (bytesToDownload > 0) {
                        lastDownloadPercent = 0;
                    }
                    MAIN_HANDLER.post(() -> {
                        AssistantUi active = currentUi;
                        if (active != null && active.isActive()) {
                            String msg = bytesToDownload > 0
                                    ? formatDownloadProgress(appContext, 0)
                                    : BinocularsMods.getString(
                                            appContext, "bin0culars_assistant_downloading_starting");
                            showStatusText(active, msg);
                        }
                    });
                }

                @Override
                public void onDownloadProgress(long totalBytesDownloaded) {
                    MAIN_HANDLER.post(() -> {
                        if (totalBytes[0] > 0) {
                            int pct = (int) Math.min(100L, (totalBytesDownloaded * 100L) / totalBytes[0]);
                            lastDownloadPercent = pct;
                            AssistantUi active = currentUi;
                            if (active != null && active.isActive()) {
                                showStatusText(active, formatDownloadProgress(appContext, pct));
                            }
                        }
                    });
                }

                @Override
                public void onDownloadCompleted() {
                    MAIN_HANDLER.post(() -> {
                        downloadInProgress = false;
                        lastDownloadPercent = -1;
                        BinocularsMods.putStoredString(PREF_LAST_STATUS, STATUS_AVAILABLE);
                        if (modelFutures != null) {
                            modelReady = true;
                        }
                        AssistantUi active = currentUi;
                        if (active != null && active.isActive()) {
                            active.statusView.setVisibility(View.GONE);
                        }
                    });
                }

                @Override
                public void onDownloadFailed(GenAiException e) {
                    MAIN_HANDLER.post(() -> {
                        downloadInProgress = false;
                        lastDownloadPercent = -1;
                        AssistantUi active = currentUi;
                        if (active != null && active.isActive()) {
                            active.statusView.setVisibility(View.GONE);
                        }
                    });
                }
            });
        } catch (Throwable ignored) {
            downloadInProgress = false;
            lastDownloadPercent = -1;
        }
    }

    private static String formatDownloadProgress(Context context, int percent) {
        String template = BinocularsMods.getString(context, "bin0culars_assistant_downloading");
        if (template.isEmpty()) {
            return "";
        }
        return String.format(Locale.getDefault(), template, percent);
    }

    private static void onModelUnavailable(AssistantUi ui) {
        modelReady = false;
        modelUnavailable = true;
        BinocularsMods.putStoredString(PREF_LAST_STATUS, STATUS_UNAVAILABLE);
        showUnavailable(ui);
        prepareLocalSearch(ui.state.context);
        refreshLocalUi(ui);
    }

    private static void showUnavailable(AssistantUi ui) {
        if (ui.isActive() && ui.statusView != null) {
            ui.statusView.setVisibility(View.GONE);
        }
    }

    private static void refreshLocalUi(AssistantUi ui) {
        if (ui == null || !ui.isActive()) {
            return;
        }
        updateLocalStatus(ui);
        if (ui.guideDownloadButton != null) {
            updateGuideButtonView(ui.state.context, ui.guideDownloadButton);
        } else if (currentTrimmedQuery(ui.state).isEmpty() && !isGuideDismissed()) {
            BinocularsMods.renderSearchResults(ui.state, "");
        }
    }

    private static void updateLocalStatus(AssistantUi ui) {
        if (ui == null || !ui.isActive() || ui.statusView == null) {
            return;
        }
        if (!modelUnavailable || !AssistantLocalModel.isSupported()) {
            return;
        }
        Context context = ui.state.context;
        if (AssistantLocalModel.isDownloading()) {
            String msg;
            if (AssistantLocalModel.isDownloadVerifying()) {
                msg = BinocularsMods.getString(context, "bin0culars_ai_model_verifying");
            } else {
                String template = BinocularsMods.getString(context, "bin0culars_ai_model_downloading");
                msg = !template.isEmpty()
                        ? String.format(Locale.getDefault(), template,
                                Math.max(0, AssistantLocalModel.getDownloadPercent()))
                        : "";
            }
            if (!msg.isEmpty()) {
                showStatusText(ui, msg);
            } else {
                ui.statusView.setVisibility(View.GONE);
            }
            return;
        }
        if (AssistantLocalModel.isSearchPreparing() || AssistantLocalModel.getSearchPreparePercent() >= 0) {
            String template = BinocularsMods.getString(context, "bin0culars_ai_model_preparing");
            int percent = Math.max(0, AssistantLocalModel.getSearchPreparePercent());
            String msg = !template.isEmpty()
                    ? String.format(Locale.getDefault(), template, percent)
                    : "";
            if (!msg.isEmpty()) {
                showStatusText(ui, msg);
            } else {
                ui.statusView.setVisibility(View.GONE);
            }
            return;
        }
        if (downloadError != null && !downloadError.isEmpty()) {
            showStatusText(ui, downloadError);
            return;
        }
        ui.statusView.setVisibility(View.GONE);
    }

    private static void updateGuideButtonView(Context context, Button button) {
        if (shouldShowDownloadButton(context)) {
            String template = BinocularsMods.getString(context, "bin0culars_ai_model_download_button");
            String size = AssistantLocalModel.formatSize(
                    context, AssistantLocalModel.getDownloadSizeBytes());
            button.setText(!template.isEmpty()
                    ? String.format(Locale.getDefault(), template, size)
                    : size);
            button.setVisibility(View.VISIBLE);
        } else {
            button.setVisibility(View.GONE);
        }
    }

    private static boolean shouldShowDownloadButton(Context context) {
        return modelUnavailable
                && AssistantLocalModel.isSupported()
                && !AssistantLocalModel.isModelInstalled(context)
                && !AssistantLocalModel.isDownloading()
                && (!canStartAutomaticDownload(context) || downloadError != null);
    }

    private static boolean canStartAutomaticDownload(Context context) {
        if (!isEnabled(context)
                || !AssistantLocalModel.isSupported()
                || BinocularsMods.getStoredBoolean(PREF_DOWNLOAD_DECLINED, false)
                || AssistantLocalModel.isModelInstalled(context)) {
            return false;
        }
        int failures = BinocularsMods.getStoredInt(PREF_DOWNLOAD_FAILURES, 0);
        long lastFailure = BinocularsMods.getStoredLong(PREF_LAST_DOWNLOAD_FAILURE, 0L);
        if (failures >= MAX_QUICK_DOWNLOAD_RETRIES
                && System.currentTimeMillis() - lastFailure < DOWNLOAD_RETRY_INTERVAL_MS) {
            return false;
        }
        if (!AssistantLocalModel.isOnUnmeteredNetwork(context)) {
            return false;
        }
        PowerManager powerManager = context.getSystemService(PowerManager.class);
        return powerManager == null || !powerManager.isPowerSaveMode();
    }

    private static void prepareLocalSearch(Context context) {
        if (!isEnabled(context)
                || !modelUnavailable
                || !AssistantLocalModel.isSupported()
                || AssistantLocalModel.isSearchFailed()) {
            return;
        }
        Context appContext = context.getApplicationContext();
        if (!AssistantLocalModel.isModelInstalled(appContext)) {
            if (AssistantLocalModel.hasExistingFiles(appContext)) {
                if (!AssistantLocalModel.isDownloading()) {
                    AssistantLocalModel.adoptExistingDownload(
                            appContext,
                            new LocalDownloadListener(appContext),
                            () -> {
                                startAutomaticDownloadIfAllowed(appContext);
                                refreshLocalUi(currentUi);
                            });
                }
                return;
            }
            startAutomaticDownloadIfAllowed(appContext);
            return;
        }
        if (AssistantLocalModel.isSearchReady() || AssistantLocalModel.isSearchPreparing()) {
            return;
        }
        List<AssistantLocalModel.SearchDocument> documents = buildDocuments(appContext);
        if (!documents.isEmpty()) {
            AssistantLocalModel.prepareSearch(appContext, documents, PREPARE_LISTENER);
        }
    }

    private static void startAutomaticDownloadIfAllowed(Context context) {
        if (AssistantLocalModel.isDownloading() || !canStartAutomaticDownload(context)) {
            return;
        }
        startLocalDownload(context, true);
    }

    private static void startManualDownload(Context context) {
        BinocularsMods.putStoredBoolean(PREF_DOWNLOAD_DECLINED, false);
        startLocalDownload(context, false);
    }

    private static void startLocalDownload(Context context, boolean automatic) {
        downloadError = null;
        AssistantLocalModel.resetSearch();
        Context appContext = context.getApplicationContext();
        AssistantLocalModel.startDownload(appContext, automatic, new LocalDownloadListener(appContext));
        refreshLocalUi(currentUi);
    }

    private static void removeDownload(Context context) {
        BinocularsMods.putStoredBoolean(PREF_DOWNLOAD_DECLINED, true);
        AssistantLocalModel.cancelDownload();
        AssistantLocalModel.deleteModel(context);
        refreshLocalUi(currentUi);
    }

    private static void showDownloadDialog(Context context) {
        if (context == null) {
            return;
        }
        String size = AssistantLocalModel.formatSize(
                context, AssistantLocalModel.getDownloadSizeBytes());
        new AlertDialog.Builder(context)
                .setTitle(BinocularsMods.getString(context, "bin0culars_ai_model_download_title"))
                .setMessage(String.format(Locale.getDefault(),
                        BinocularsMods.getString(context, "bin0culars_ai_model_download_message"),
                        size))
                .setPositiveButton(BinocularsMods.getString(context, "bin0culars_ai_model_download"),
                        (d, w) -> startManualDownload(context))
                .setNegativeButton(BinocularsMods.getString(context, "bin0culars_ai_model_cancel"), null)
                .show();
    }

    private static void showDeleteDialog(Context context) {
        if (context == null) {
            return;
        }
        String size = AssistantLocalModel.formatSize(
                context, AssistantLocalModel.getDownloadSizeBytes());
        new AlertDialog.Builder(context)
                .setTitle(BinocularsMods.getString(context, "bin0culars_ai_model_remove_title"))
                .setMessage(String.format(Locale.getDefault(),
                        BinocularsMods.getString(context, "bin0culars_ai_model_remove_message"),
                        size))
                .setPositiveButton(BinocularsMods.getString(context, "bin0culars_ai_model_remove"),
                        (d, w) -> removeDownload(context))
                .setNegativeButton(BinocularsMods.getString(context, "bin0culars_ai_model_keep"), null)
                .show();
    }

    private static final class LocalDownloadListener implements AssistantLocalModel.DownloadListener {
        private final Context context;

        LocalDownloadListener(Context context) {
            this.context = context.getApplicationContext();
        }

        @Override
        public void onProgress(int percent) {
            refreshLocalUi(currentUi);
        }

        @Override
        public void onVerifying() {
            refreshLocalUi(currentUi);
        }

        @Override
        public void onCompleted() {
            BinocularsMods.putStoredInt(PREF_DOWNLOAD_FAILURES, 0);
            BinocularsMods.putStoredLong(PREF_LAST_DOWNLOAD_FAILURE, 0L);
            downloadError = null;
            AssistantUi ui = currentUi;
            if (ui != null && ui.isActive() && modelUnavailable) {
                prepareLocalSearch(context);
            } else {
                List<AssistantLocalModel.SearchDocument> documents = buildDocuments(context);
                if (!documents.isEmpty()) {
                    AssistantLocalModel.indexInBackground(context, documents, INDEX_LISTENER);
                }
            }
            refreshLocalUi(ui);
        }

        @Override
        public void onFailed(String message) {
            if (message != null && !message.isEmpty()) {
                downloadError = message;
                BinocularsMods.putStoredInt(
                        PREF_DOWNLOAD_FAILURES,
                        BinocularsMods.getStoredInt(PREF_DOWNLOAD_FAILURES, 0) + 1);
                BinocularsMods.putStoredLong(
                        PREF_LAST_DOWNLOAD_FAILURE, System.currentTimeMillis());
            }
            refreshLocalUi(currentUi);
        }

        @Override
        public void onPaused() {
            refreshLocalUi(currentUi);
        }
    }

    private static final AssistantLocalModel.PrepareListener INDEX_LISTENER =
            new AssistantLocalModel.PrepareListener() {
                @Override
                public void onProgress(int percent) {
                    refreshLocalUi(currentUi);
                }

                @Override
                public void onReady() {
                    AssistantUi ui = currentUi;
                    if (ui != null && ui.isActive() && modelUnavailable) {
                        prepareLocalSearch(ui.state.context);
                    }
                    refreshLocalUi(ui);
                }

                @Override
                public void onFailed() {
                    refreshLocalUi(currentUi);
                }
            };

    private static final AssistantLocalModel.PrepareListener PREPARE_LISTENER =
            new AssistantLocalModel.PrepareListener() {
                @Override
                public void onProgress(int percent) {
                    refreshLocalUi(currentUi);
                }

                @Override
                public void onReady() {
                    refreshLocalUi(currentUi);
                }

                @Override
                public void onFailed() {
                    refreshLocalUi(currentUi);
                }
            };

    private static List<AssistantLocalModel.SearchDocument> buildDocuments(Context context) {
        List<SettingEntry> entries = BinocularsMods.getEntries();
        List<AssistantLocalModel.SearchDocument> documents =
                new ArrayList<>(entries.size() + BuiltInSettings.ENTRIES.size());
        for (SettingEntry entry : entries) {
            String title = BinocularsMods.getString(context, "bin0culars_" + entry.key + "_title");
            if (title.isEmpty()) {
                continue;
            }
            String text = buildModSearchText(context, entry, title);
            documents.add(new AssistantLocalModel.SearchDocument(
                    entry.key, AssistantLocalModel.buildDocumentText(title, text)));
        }
        for (BuiltInSettings.Entry builtIn : BuiltInSettings.ENTRIES) {
            String title = BuiltInSettings.getTitle(context, builtIn);
            if (title.isEmpty()) {
                continue;
            }
            String text = buildBuiltInSearchText(context, builtIn);
            documents.add(new AssistantLocalModel.SearchDocument(
                    BuiltInSettings.KEY_PREFIX + builtIn.id,
                    AssistantLocalModel.buildDocumentText(title, text)));
        }
        return documents;
    }

    private static String buildModSearchText(Context context, SettingEntry entry, String title) {
        List<String> parts = new ArrayList<>();
        String summary = BinocularsMods.getString(context, "bin0culars_" + entry.key + "_summary");
        if (!summary.isEmpty()) {
            parts.add(summary);
        }
        if (entry.customRowClass != null) {
            String customSummary = BinocularsMods.getCustomRowSummary(context, entry);
            if (!customSummary.isEmpty() && !customSummary.equals(summary)) {
                parts.add(customSummary);
            }
        }
        for (String choiceVal : entry.choiceValues) {
            String label = BinocularsMods.getString(
                    context, "bin0culars_" + entry.key + "_choice_" + choiceVal);
            String effective = !label.isEmpty() ? label : choiceVal;
            if (!effective.isEmpty()) {
                parts.add(effective);
            }
        }
        String keyWords = entry.key.replace('_', ' ').trim();
        if (!keyWords.isEmpty()) {
            parts.add(keyWords);
        }
        String aiHint = BinocularsMods.getString(context, "bin0culars_" + entry.key + "_ai_hint");
        if (!aiHint.isEmpty()) {
            parts.add(aiHint);
        }
        String sectionTitle = BinocularsMods.getString(context, "bin0culars_section_" + entry.sectionId);
        String pagePath = !sectionTitle.isEmpty() ? sectionTitle : entry.sectionId;
        if (entry.groupId != null) {
            String groupTitle = BinocularsMods.getString(context, "bin0culars_group_" + entry.groupId);
            if (!groupTitle.isEmpty()) {
                pagePath = pagePath + " \u203A " + groupTitle;
            }
        }
        if (!pagePath.isEmpty()) {
            parts.add(pagePath);
        }
        String text = String.join(". ", parts);
        String synonyms = buildSynonymText(title + " " + text);
        return synonyms.isEmpty() ? text : text + ". " + synonyms;
    }

    private static String buildBuiltInSearchText(Context context, BuiltInSettings.Entry builtIn) {
        List<String> parts = new ArrayList<>();
        String path = BuiltInSettings.getPath(context, builtIn);
        if (!path.isEmpty()) {
            parts.add(path);
        }
        String does = BuiltInSettings.getDoes(context, builtIn);
        if (!does.isEmpty()) {
            parts.add(does);
        }
        if (builtIn.keywords.length > 0) {
            String keywordText = String.join(", ", builtIn.keywords);
            if (!keywordText.isEmpty()) {
                parts.add(keywordText);
            }
        }
        return String.join(". ", parts);
    }

    private static String buildSynonymText(String text) {
        String normalized = normalizeText(text);
        Set<String> extra = new LinkedHashSet<>();
        for (String[] group : CONCEPT_GROUPS) {
            if (group == AUTOPLAY_GROUP) {
                continue;
            }
            boolean mentioned = false;
            for (String term : group) {
                if (matchesWholeTerm(normalized, term)) {
                    mentioned = true;
                    break;
                }
            }
            if (!mentioned) {
                continue;
            }
            for (String term : group) {
                if (!matchesWholeTerm(normalized, term)) {
                    extra.add(term);
                }
            }
        }
        return String.join(", ", extra);
    }

    private static void runLocalSearch(AssistantUi ui, String query, int reqId) {
        Context context = ui.state.context;
        AssistantLocalModel.search(query, new AssistantLocalModel.SearchListener() {
            @Override
            public void onResults(List<AssistantLocalModel.SearchHit> hits) {
                if (reqId != activeRequestId || !ui.isActive()
                        || !query.equals(currentTrimmedQuery(ui.state))) {
                    return;
                }
                List<MatchResult> goodHits = new ArrayList<>();
                List<MatchResult> looseHits = new ArrayList<>();
                List<BuiltInResult> builtInMatches = new ArrayList<>();
                Set<String> seenBuiltInKeys = new HashSet<>();

                for (AssistantLocalModel.SearchHit hit : hits) {
                    if (hit.key.startsWith(BuiltInSettings.KEY_PREFIX)) {
                        BuiltInSettings.Entry builtIn = BuiltInSettings.findByKey(hit.key);
                        if (builtIn != null
                                && !BuiltInSettings.getTitle(context, builtIn).isEmpty()
                                && hit.score >= LOCAL_SEARCH_MIN_SCORE
                                && builtInMatches.size() < MAX_BUILTIN_RESULTS
                                && seenBuiltInKeys.add(hit.key)) {
                            builtInMatches.add(new BuiltInResult(builtIn, null));
                        }
                        continue;
                    }
                    SettingEntry entry = BinocularsMods.findEntry(hit.key);
                    if (entry == null
                            || BinocularsMods.getString(context, "bin0culars_" + entry.key + "_title").isEmpty()) {
                        continue;
                    }
                    if (hit.score >= LOCAL_SEARCH_GOOD_SCORE) {
                        goodHits.add(new MatchResult(entry, null));
                    } else if (hit.score >= LOCAL_SEARCH_MIN_SCORE) {
                        looseHits.add(new MatchResult(entry, null));
                    }
                }
                for (BuiltInResult kw : scoreBuiltIns(context, query)) {
                    if (builtInMatches.size() >= MAX_BUILTIN_RESULTS) {
                        break;
                    }
                    if (seenBuiltInKeys.add(BuiltInSettings.KEY_PREFIX + kw.entry.id)) {
                        builtInMatches.add(kw);
                    }
                }

                List<KeywordCandidate> scored = scoreKeywordCandidates(context, query);
                // Every query has a closest setting, so a weak match with no keyword or app word
                // is treated as unrelated to the app.
                AssistantLocalModel.SearchHit bestModHit = null;
                for (AssistantLocalModel.SearchHit hit : hits) {
                    if (!hit.key.startsWith(BuiltInSettings.KEY_PREFIX)) {
                        bestModHit = hit;
                        break;
                    }
                }
                boolean weak = bestModHit == null || bestModHit.score < LOCAL_SEARCH_MIN_SCORE;
                if ((bestModHit == null || (weak && scored.isEmpty() && !hasAppWord(query)))
                        && builtInMatches.isEmpty()) {
                    renderOffTopic(ui, query, pickCannedQuip(context, query));
                    return;
                }

                int split = Math.min(MAX_RESULTS, goodHits.size());
                List<MatchResult> exact = split > 0
                        ? addLinkedSettings(context, new ArrayList<>(goodHits.subList(0, split)))
                        : Collections.emptyList();
                List<MatchResult> more = new ArrayList<>();
                for (int i = split; i < goodHits.size() && more.size() < LOCAL_SEARCH_MORE_RESULTS; i++) {
                    more.add(goodHits.get(i));
                }
                for (int i = 0; i < looseHits.size() && more.size() < LOCAL_SEARCH_MORE_RESULTS; i++) {
                    more.add(looseHits.get(i));
                }
                boolean weakOnly = exact.isEmpty() && more.isEmpty()
                        && selectTopKeywords(context, scored).isEmpty()
                        && !scored.isEmpty();
                more.addAll(selectMoreKeywords(context, query, scored, weakOnly));
                renderResults(ui, query, exact, filterOutSeen(exact, more), builtInMatches);
            }

            @Override
            public void onError() {
                if (reqId == activeRequestId && ui.isActive()
                        && query.equals(currentTrimmedQuery(ui.state))) {
                    renderKeywordResults(ui, query, reqId, false);
                }
            }
        });
    }

    private static void showStatusText(AssistantUi ui, String text) {
        if (!ui.isActive() || ui.statusView == null || text == null || text.isEmpty()) {
            return;
        }
        ui.statusView.setText(text);
        ui.statusView.setVisibility(View.VISIBLE);
    }

    private static void hideLookingStatus(AssistantUi ui) {
        if (ui.isActive() && ui.statusView != null && modelReady && !modelUnavailable) {
            ui.statusView.setVisibility(View.GONE);
        }
    }

    private static final class CandidateBundle {
        final String details;
        final Set<String> keys;
        final Set<String> builtInKeys;

        CandidateBundle(String details, Set<String> keys, Set<String> builtInKeys) {
            this.details = details;
            this.keys = keys;
            this.builtInKeys = builtInKeys;
        }
    }

    private interface GeminiResponseHandler {
        void onSuccess(GenerateContentResponse response);

        void onFailure();
    }

    private static void executeGeminiRequest(
            AssistantUi ui,
            int reqId,
            GenerateContentRequest request,
            GeminiResponseHandler handler) {
        final int callId = ++geminiCallSeq;
        inFlightGeminiCallId = callId;
        try {
            ListenableFuture<GenerateContentResponse> future =
                    modelFutures.generateContent(request);
            future.addListener(() -> {
                if (inFlightGeminiCallId == callId) {
                    inFlightGeminiCallId = 0;
                }
                if (reqId != activeRequestId || !ui.isActive()) {
                    runPendingGemini();
                    return;
                }
                GenerateContentResponse response;
                try {
                    response = future.get();
                } catch (Throwable ignored) {
                    handler.onFailure();
                    runPendingGemini();
                    return;
                }
                handler.onSuccess(response);
                runPendingGemini();
            }, mainExecutor(ui.state.context));
        } catch (Throwable ignored) {
            if (inFlightGeminiCallId == callId) {
                inFlightGeminiCallId = 0;
            }
            if (reqId != activeRequestId || !ui.isActive()) {
                runPendingGemini();
                return;
            }
            handler.onFailure();
            runPendingGemini();
        }
    }

    private static void runModelQuery(AssistantUi ui, String query, int reqId) {
        DialogState state = ui.state;
        String pageMap = buildAssistantPageMap(state.context);
        Map<String, String> pageTitles = parsePageTitles(pageMap);
        String routePrompt = buildRoutePrompt(pageMap, query);
        executeGeminiRequest(ui, reqId, buildSteadyRequest(routePrompt), new GeminiResponseHandler() {
            @Override
            public void onSuccess(GenerateContentResponse response) {
                String replyText = extractResponseText(response);
                if (isOffTopicReply(replyText)) {
                    runQuipQuery(ui, query, reqId, 0);
                    return;
                }
                List<String> chosenPages = parsePageIds(pageTitles, replyText);
                if (chosenPages.isEmpty()) {
                    renderKeywordResults(ui, query, reqId, true);
                    return;
                }
                String firstPageTitle = pageTitles.get(chosenPages.get(0));
                String lookingTpl = BinocularsMods.getString(
                        state.context, "bin0culars_assistant_looking");
                if (!lookingTpl.isEmpty() && firstPageTitle != null && !firstPageTitle.isEmpty()) {
                    showStatusText(ui, String.format(Locale.getDefault(), lookingTpl, firstPageTitle));
                }
                CandidateBundle bundle = buildCandidateDetails(state.context, query, chosenPages);
                if (bundle.details.isEmpty() || (bundle.keys.isEmpty() && bundle.builtInKeys.isEmpty())) {
                    renderKeywordResults(ui, query, reqId, true);
                    return;
                }
                runDetailQuery(ui, query, reqId, bundle);
            }

            @Override
            public void onFailure() {
                renderKeywordResults(ui, query, reqId, false);
            }
        });
    }

    private static void runDetailQuery(
            AssistantUi ui, String query, int reqId, CandidateBundle bundle) {
        DialogState state = ui.state;
        String detailPrompt = buildDetailPrompt(bundle.details, query);
        executeGeminiRequest(ui, reqId, buildSteadyRequest(detailPrompt), new GeminiResponseHandler() {
            @Override
            public void onSuccess(GenerateContentResponse response) {
                String replyText = extractResponseText(response);
                if (isOffTopicReply(replyText)) {
                    runQuipQuery(ui, query, reqId, 0);
                    return;
                }
                ModelReply parsed = parseModelReply(bundle, replyText);
                List<MatchResult> matches = parsed.mods;
                List<BuiltInResult> builtIns = parsed.builtIns;
                if (matches.isEmpty() && builtIns.isEmpty()) {
                    renderKeywordResults(ui, query, reqId, true);
                    return;
                }
                setLoading(ui, false);
                if (matches.size() < MAX_RESULTS) {
                    matches = mergeKeywordFallbacks(state.context, query, matches);
                }
                matches = addLinkedSettings(state.context, matches);
                List<MatchResult> more = filterOutSeen(
                        matches, selectMoreKeywords(state.context, query, null, false));
                if (builtIns.isEmpty()) {
                    builtIns = scoreBuiltIns(state.context, query);
                }
                renderResults(ui, query, matches, more, builtIns);
            }

            @Override
            public void onFailure() {
                renderKeywordResults(ui, query, reqId, true);
            }
        });
    }

    private static void runQuipQuery(
            AssistantUi ui, String query, int reqId, int attempt) {
        boolean includeRecent = attempt < 2;
        String quipPrompt = buildQuipPrompt(query, includeRecent);
        GenerateContentRequest request;
        try {
            GenerateContentRequest.Builder builder =
                    GenerateContentRequest.Companion.builder(new TextPart(quipPrompt));
            builder.setTemperature(QUIP_TEMPERATURE);
            builder.setTopK(QUIP_TOP_K);
            builder.setSeed(QUIP_RANDOM.nextInt(Integer.MAX_VALUE));
            builder.setMaxOutputTokens(QUIP_MAX_OUTPUT_TOKENS);
            request = builder.build();
        } catch (Throwable ignored) {
            if (reqId != activeRequestId || !ui.isActive()) {
                runPendingGemini();
                return;
            }
            handleQuipFailure(ui, query, reqId, attempt);
            return;
        }
        executeGeminiRequest(ui, reqId, request, new GeminiResponseHandler() {
            @Override
            public void onSuccess(GenerateContentResponse response) {
                String quip = parseQuipReply(extractResponseText(response), includeRecent);
                if (quip.isEmpty()) {
                    handleQuipFailure(ui, query, reqId, attempt);
                    return;
                }
                recordRecentQuip(quip);
                setLoading(ui, false);
                renderOffTopic(ui, query, quip);
            }

            @Override
            public void onFailure() {
                handleQuipFailure(ui, query, reqId, attempt);
            }
        });
    }

    private static void handleQuipFailure(
            AssistantUi ui, String query, int reqId, int attempt) {
        if (attempt < 2) {
            runQuipQuery(ui, query, reqId, attempt + 1);
            return;
        }
        setLoading(ui, false);
        renderOffTopic(ui, query, pickCannedQuip(ui.state.context, query));
    }

    private static GenerateContentRequest buildSteadyRequest(String prompt) {
        GenerateContentRequest.Builder builder = GenerateContentRequest.Companion.builder(new TextPart(prompt));
        builder.setTemperature(STEADY_TEMPERATURE);
        return builder.build();
    }

    private static String buildAssistantPageMap(Context context) {
        String modPages = BinocularsMods.getPageMap(context);
        String builtInTitles = BuiltInSettings.getCatalogTitles(context);
        if (builtInTitles.isEmpty()) {
            return modPages;
        }
        String redditLine = BuiltInSettings.PAGE_ID
                + " | Reddit's own settings (not mods) | "
                + builtInTitles;
        return modPages.isEmpty() ? redditLine : modPages + "\n" + redditLine;
    }

    private static CandidateBundle buildCandidateDetails(
            Context context, String query, List<String> chosenPages) {
        List<SettingEntry> allEntries = BinocularsMods.getEntries();
        List<SettingEntry> ordered = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();

        for (String pageId : chosenPages) {
            if (BuiltInSettings.PAGE_ID.equals(pageId)) {
                continue;
            }
            int slash = pageId.indexOf('/');
            String sectionId = slash >= 0 ? pageId.substring(0, slash) : pageId;
            String groupId = slash >= 0 ? pageId.substring(slash + 1) : null;
            for (SettingEntry entry : allEntries) {
                if (!sectionId.equals(entry.sectionId)) {
                    continue;
                }
                if (groupId != null && !groupId.equals(entry.groupId)) {
                    continue;
                }
                if (BinocularsMods.getString(context, "bin0culars_" + entry.key + "_title").isEmpty()) {
                    continue;
                }
                if (seenKeys.add(entry.key)) {
                    ordered.add(entry);
                }
            }
        }

        int pageEntryCount = ordered.size();
        for (int i = 0; i < pageEntryCount; i++) {
            for (SettingEntry linked : findLinkedEntries(context, ordered.get(i), null)) {
                if (seenKeys.add(linked.key)) {
                    ordered.add(linked);
                }
            }
        }

        for (MatchResult kw : rankByKeywords(context, query, MAX_RESULTS)) {
            if (seenKeys.add(kw.entry.key)) {
                ordered.add(kw.entry);
            }
        }

        StringBuilder sb = new StringBuilder();
        Set<String> includedKeys = new HashSet<>();
        for (SettingEntry entry : ordered) {
            appendCandidateDetail(
                    sb, BinocularsMods.getSettingDetail(context, entry), entry.key, includedKeys);
        }

        boolean redditRouted = chosenPages.contains(BuiltInSettings.PAGE_ID);
        Set<String> includedBuiltInKeys = new HashSet<>();
        for (BuiltInSettings.Entry entry : collectBuiltInCandidates(context, query, redditRouted)) {
            if (!appendCandidateDetail(
                    sb,
                    BuiltInSettings.getDetail(context, entry),
                    BuiltInSettings.KEY_PREFIX + entry.id,
                    includedBuiltInKeys)) {
                break;
            }
        }
        return new CandidateBundle(sb.toString(), includedKeys, includedBuiltInKeys);
    }

    private static boolean appendCandidateDetail(
            StringBuilder sb, String detail, String key, Set<String> includedKeys) {
        if (detail.isEmpty()) {
            return true;
        }
        int extra = sb.length() > 0 ? 2 + detail.length() : detail.length();
        if (sb.length() > 0 && sb.length() + extra > MAX_DETAIL_CHARS) {
            return false;
        }
        if (sb.length() > 0) {
            sb.append("\n\n");
        }
        sb.append(detail);
        includedKeys.add(key);
        return true;
    }

    private static List<BuiltInSettings.Entry> collectBuiltInCandidates(
            Context context, String query, boolean redditRouted) {
        if (redditRouted) {
            return BuiltInSettings.ENTRIES;
        }
        List<BuiltInResult> matched = scoreBuiltIns(context, query);
        List<BuiltInSettings.Entry> entries = new ArrayList<>(matched.size());
        for (BuiltInResult item : matched) {
            entries.add(item.entry);
        }
        return entries;
    }

    private static void renderKeywordResults(
            AssistantUi ui, String query, int reqId, boolean modelPath) {
        Context context = ui.state.context;
        List<KeywordCandidate> scored = scoreKeywordCandidates(context, query);
        List<MatchResult> top = selectTopKeywords(context, scored);
        List<BuiltInResult> builtIns = scoreBuiltIns(context, query);
        boolean weakOnly = top.isEmpty() && !scored.isEmpty();
        if (top.isEmpty() && scored.isEmpty() && builtIns.isEmpty() && !hasAppWord(query)) {
            if (modelPath) {
                runQuipQuery(ui, query, reqId, 0);
            } else {
                setLoading(ui, false);
                renderOffTopic(ui, query, pickCannedQuip(context, query));
            }
            return;
        }
        setLoading(ui, false);
        if (weakOnly) {
            int split = Math.min(MAX_RESULTS, scored.size());
            top = toMatchResults(context, scored, split, false);
        }
        top = addLinkedSettings(context, top);
        List<MatchResult> more = filterOutSeen(
                top, selectMoreKeywords(context, query, scored, weakOnly));
        renderResults(ui, query, top, more, builtIns);
    }

    private static List<MatchResult> filterOutSeen(
            List<MatchResult> shown, List<MatchResult> candidates) {
        if (candidates.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> seenKeys = new HashSet<>();
        for (MatchResult match : shown) {
            seenKeys.add(match.entry.key);
        }
        List<MatchResult> remaining = new ArrayList<>();
        for (MatchResult candidate : candidates) {
            if (seenKeys.add(candidate.entry.key)) {
                remaining.add(new MatchResult(candidate.entry, null));
            }
        }
        return remaining;
    }

    private static void setLoading(AssistantUi ui, boolean loading) {
        if (ui.progressBar != null) {
            ui.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
    }

    private static List<MatchResult> mergeKeywordFallbacks(
            Context context, String query, List<MatchResult> modelMatches) {
        List<MatchResult> merged = new ArrayList<>(modelMatches);
        Set<String> seenKeys = new HashSet<>();
        for (MatchResult match : modelMatches) {
            seenKeys.add(match.entry.key);
        }
        for (MatchResult kw : rankByKeywords(context, query, MAX_RESULTS)) {
            if (merged.size() >= MAX_RESULTS) {
                break;
            }
            if (seenKeys.add(kw.entry.key)) {
                merged.add(new MatchResult(kw.entry, null));
            }
        }
        return merged;
    }

    private static String buildRoutePrompt(String pageMap, String userQuery) {
        return "You route a user's request to pages of a Reddit app's mod settings.\n"
                + "Pages, one per line: id | page | settings on it\n" + pageMap + "\n"
                + "Request: " + userQuery + "\n"
                + "Reply with the ids of 1 to 4 pages that could hold the answer, best first, one per line. Include pages for every part of the request.\n"
                + "Pick reddit only for things Reddit's own settings control; still list mod pages that could help.\n"
                + "If the request is not about using or changing a Reddit app at all, reply exactly: offtopic\n"
                + "If no page fits, reply exactly: none";
    }

    private static String buildQuipPrompt(String userQuery, boolean includeRecent) {
        return "Write a cheeky one-liner reacting to a request typed into the wrong place. Tease the request itself with a pun or playful exaggeration. Kind, never mean. Under 18 words.\n"
                + "Examples of the style (do not reuse them):\n"
                + "Request: walk my dog -> Line: I'd love to, but I have no legs and frankly no leash.\n"
                + "Request: fix my car -> Line: My mechanical skills peak at toggling switches. Your engine deserves better.\n"
                + "Request: write my essay -> Line: Your teacher would spot my writing instantly. Too many toggles.\n"
                + "Request: tell me a joke -> Line: You're asking a settings screen for comedy. That's the joke.\n"
                + (includeRecent && !recentQuips.isEmpty()
                        ? "Avoid repeating: " + String.join(" / ", recentQuips) + "\n"
                        : "")
                + "Request: " + userQuery + " -> Line:";
    }

    private static String buildDetailPrompt(String details, String userQuery) {
        return "You help a user change settings of a Reddit app mod. Settings that may fit:\n"
                + details + "\n"
                + "Request: " + userQuery + "\n"
                + "Some requests need two settings used together (one turns a feature on, another arranges or tunes it). List every setting that is part of the answer.\n"
                + "Only pick a setting whose 'does' text does what the request asks. A different property of the same thing does not count.\n"
                + "Settings whose key starts with builtin_ are in Reddit's own settings; for those, say what to pick there.\n"
                + "Reply with 0 to 7 lines, best first, each exactly:\n"
                + "key | what to do with it for this request, under 16 words: name the option to pick or the steps (for example: pick Never; add Search, then drag it between Home and Inbox). Say 'already on' if it is already set. Never just repeat the request.\n"
                + "If none fit, reply exactly: none";
    }

    private static String extractResponseText(GenerateContentResponse response) {
        if (response == null) {
            return "";
        }
        List<Candidate> candidates = response.getCandidates();
        if (candidates == null || candidates.isEmpty()) {
            return "";
        }
        Candidate first = candidates.get(0);
        if (first == null) {
            return "";
        }
        String text = first.getText();
        return text != null ? text : "";
    }

    private static boolean isOffTopicReply(String replyText) {
        if (replyText == null) {
            return false;
        }
        String firstLine = null;
        for (String rawLine : replyText.split("\\r?\\n")) {
            String trimmed = rawLine.trim();
            if (!trimmed.isEmpty()) {
                firstLine = trimmed;
                break;
            }
        }
        if (firstLine == null) {
            return false;
        }
        int pipe = firstLine.indexOf('|');
        String markerPart = pipe >= 0 ? firstLine.substring(0, pipe) : firstLine;
        String cleanedMarker = markerPart
                .replaceFirst("^(?:\\s*(?:[-*•`\"']|\\d+[.)]))+\\s*", "")
                .replaceAll("[`*\"'\\s:]+$", "");
        return "offtopic".equalsIgnoreCase(cleanedMarker)
                || (pipe < 0 && cleanedMarker.toLowerCase(Locale.ROOT).startsWith("offtopic")
                        && (cleanedMarker.length() == 8
                                || !Character.isLetterOrDigit(cleanedMarker.charAt(8))));
    }

    private static void recordRecentQuip(String quip) {
        recentQuips.remove(quip);
        recentQuips.add(quip);
        while (recentQuips.size() > MAX_RECENT_QUIPS) {
            recentQuips.remove(0);
        }
    }

    private static String parseQuipReply(String raw, boolean rejectRepeats) {
        if (raw == null) {
            return "";
        }
        String firstLine = "";
        for (String line : raw.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                firstLine = trimmed;
                break;
            }
        }
        if (firstLine.isEmpty()) {
            return "";
        }
        String stripped = firstLine
                .replaceFirst("(?i)^Request:.*?->\\s*", "")
                .replaceFirst("(?i)^Line:\\s*", "")
                .replaceFirst("^.*?(?:->|\u2192)\\s*", "")
                .replaceFirst("(?i)^Line:\\s*", "");
        String quip = cleanQuip(stripped);
        return isRejectedQuip(quip, rejectRepeats) ? "" : quip;
    }

    private static boolean isRejectedQuip(String quip, boolean rejectRepeats) {
        if (quip.isEmpty()) {
            return true;
        }
        String lower = quip.toLowerCase(Locale.ROOT);
        for (String phrase : REJECTED_QUIP_PHRASES) {
            if (lower.contains(phrase)) {
                return true;
            }
        }
        for (String example : EXAMPLE_QUIPS) {
            if (quip.equalsIgnoreCase(example)) {
                return true;
            }
        }
        if (rejectRepeats) {
            for (String recent : recentQuips) {
                if (quip.equalsIgnoreCase(recent)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String cleanQuip(String raw) {
        String s = raw.replaceAll("\\s+", " ").trim()
                .replace("`", "")
                .replace("**", "")
                .replace("__", "")
                .replaceAll("^[\"'*\\s]+|[\"'*\\s]+$", "");
        if (s.length() > MAX_QUIP_LENGTH) {
            int space = s.lastIndexOf(' ', MAX_QUIP_LENGTH - 1);
            int cut = space > 0 ? space : MAX_QUIP_LENGTH - 1;
            s = s.substring(0, cut).trim() + "\u2026";
        }
        return s;
    }

    private static String pickCannedQuip(Context context, String query) {
        int hash = query.trim().toLowerCase(Locale.ROOT).hashCode();
        int index = (hash == Integer.MIN_VALUE ? 0 : Math.abs(hash)) % 5 + 1;
        return BinocularsMods.getString(context, "bin0culars_assistant_quip_" + index);
    }

    private static boolean hasAppWord(String query) {
        return matchesAnyTerm(normalizeText(query), APP_WORDS);
    }

    private static Map<String, String> parsePageTitles(String pageMap) {
        if (pageMap == null || pageMap.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> titles = new LinkedHashMap<>();
        for (String line : pageMap.split("\n")) {
            int first = line.indexOf(" | ");
            if (first <= 0) {
                continue;
            }
            int second = line.indexOf(" | ", first + 3);
            if (second <= first + 3) {
                continue;
            }
            titles.put(line.substring(0, first), line.substring(first + 3, second));
        }
        return titles;
    }

    private static List<String> parsePageIds(Map<String, String> pageTitles, String replyText) {
        if (replyText == null) {
            return Collections.emptyList();
        }
        String trimmed = replyText.trim();
        String normalizedNone = trimmed.replaceAll("[\\p{Punct}\\s]+$", "");
        if (trimmed.isEmpty() || "none".equalsIgnoreCase(normalizedNone)) {
            return Collections.emptyList();
        }
        List<String> ids = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String rawLine : trimmed.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            int pipe = line.indexOf('|');
            String rawId = pipe >= 0 ? line.substring(0, pipe) : line;
            String id = cleanReplyKey(rawId);
            if (pageTitles.containsKey(id) && seen.add(id)) {
                ids.add(id);
                if (ids.size() >= MAX_STEP1_PAGES) {
                    break;
                }
            }
        }
        return ids;
    }

    private static ModelReply parseModelReply(CandidateBundle bundle, String replyText) {
        if (replyText == null) {
            return new ModelReply(Collections.emptyList(), Collections.emptyList());
        }
        String trimmed = replyText.trim();
        String normalizedNone = trimmed.replaceAll("[\\p{Punct}\\s]+$", "");
        if (trimmed.isEmpty() || "none".equalsIgnoreCase(normalizedNone)) {
            return new ModelReply(Collections.emptyList(), Collections.emptyList());
        }
        Set<String> seenMods = new HashSet<>();
        Set<String> seenBuiltIns = new HashSet<>();
        List<MatchResult> mods = new ArrayList<>();
        List<BuiltInResult> builtIns = new ArrayList<>();
        String[] lines = trimmed.split("\\r?\\n");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            int pipe = line.indexOf('|');
            if (pipe <= 0) {
                continue;
            }
            String key = cleanReplyKey(line.substring(0, pipe));
            String reason = line.substring(pipe + 1).trim();
            if (key.startsWith(BuiltInSettings.KEY_PREFIX)) {
                if (builtIns.size() >= MAX_BUILTIN_RESULTS
                        || !bundle.builtInKeys.contains(key)
                        || !seenBuiltIns.add(key)) {
                    continue;
                }
                BuiltInSettings.Entry entry = BuiltInSettings.findByKey(key);
                if (entry != null) {
                    builtIns.add(new BuiltInResult(entry, reason));
                }
            } else {
                if (mods.size() >= MAX_RESULTS
                        || !bundle.keys.contains(key)
                        || !seenMods.add(key)) {
                    continue;
                }
                SettingEntry entry = BinocularsMods.findEntry(key);
                if (entry != null) {
                    mods.add(new MatchResult(entry, reason));
                }
            }
        }
        return new ModelReply(mods, builtIns);
    }

    private static String cleanReplyKey(String rawKey) {
        return rawKey.replaceFirst("^(?:\\s*(?:[-*•`\\[]|\\d+[.)]))+\\s*", "")
                .replaceAll("[`\\]\\s]+$", "");
    }

    private static Map<String, String[]> buildConceptLookup() {
        Map<String, String[]> map = new HashMap<>();
        for (String[] group : CONCEPT_GROUPS) {
            for (String term : group) {
                map.put(term, group);
            }
        }
        return map;
    }

    private static String[] findConceptGroup(String term) {
        String[] group = CONCEPT_LOOKUP.get(term);
        if (group == null && term.endsWith("s") && term.length() > 3) {
            group = CONCEPT_LOOKUP.get(term.substring(0, term.length() - 1));
        }
        return group;
    }

    static List<SettingEntry> findLinkedEntries(
            Context context, SettingEntry entry, String preloadedSummary) {
        String summary = preloadedSummary;
        if (summary == null) {
            summary = BinocularsMods.getString(context, "bin0culars_" + entry.key + "_summary");
            if (summary.isEmpty() && entry.customRowClass != null) {
                summary = BinocularsMods.getCustomRowSummary(context, entry);
            }
        }
        String normalizedSummary = normalizeText(summary);
        if (normalizedSummary.isEmpty()) {
            return Collections.emptyList();
        }
        List<SettingEntry> linked = new ArrayList<>();
        for (SettingEntry other : BinocularsMods.getEntries()) {
            if (other.key.equals(entry.key)) {
                continue;
            }
            String otherTitle = BinocularsMods.getString(
                    context, "bin0culars_" + other.key + "_title");
            String normalizedOther = normalizeText(otherTitle);
            if (!normalizedOther.isEmpty() && matchesWholeTerm(normalizedSummary, normalizedOther)) {
                linked.add(other);
            }
        }
        return linked;
    }

    private static List<MatchResult> addLinkedSettings(
            Context context, List<MatchResult> top) {
        if (top.isEmpty()) {
            return top;
        }
        Set<String> seenKeys = new HashSet<>();
        for (MatchResult match : top) {
            seenKeys.add(match.entry.key);
        }
        String reasonFmt = BinocularsMods.getString(context, "bin0culars_assistant_linked_reason");
        List<MatchResult> expanded = new ArrayList<>(top.size() * 2);
        for (MatchResult match : top) {
            expanded.add(match);
            String parentTitle = BinocularsMods.getString(
                    context, "bin0culars_" + match.entry.key + "_title");
            for (SettingEntry other : findLinkedEntries(context, match.entry, null)) {
                if (seenKeys.add(other.key)) {
                    String reason = !reasonFmt.isEmpty()
                            ? String.format(Locale.getDefault(), reasonFmt, parentTitle)
                            : parentTitle;
                    expanded.add(new MatchResult(other, reason));
                    break;
                }
            }
        }
        return expanded;
    }

    private static List<MatchResult> rankByKeywords(Context context, String query, int limit) {
        List<KeywordCandidate> scored = scoreKeywordCandidates(context, query);
        if (limit <= MAX_RESULTS) {
            return selectTopKeywords(context, scored);
        }
        return toMatchResults(context, scored, Math.min(limit, scored.size()), true);
    }

    private static List<KeywordCandidate> scoreKeywordCandidates(Context context, String query) {
        List<QueryConcept> concepts = extractQueryConcepts(query);
        if (concepts.isEmpty()) {
            return Collections.emptyList();
        }
        boolean queryHasAppWord = hasAppWord(query);
        List<SettingEntry> entries = BinocularsMods.getEntries();
        List<KeywordCandidate> candidates = new ArrayList<>();
        for (String sectionId : BinocularsMods.getOrderedSections(context, entries)) {
            for (SettingEntry entry : entries) {
                if (!sectionId.equals(entry.sectionId)) {
                    continue;
                }
                String title = normalizeText(
                        BinocularsMods.getString(context, "bin0culars_" + entry.key + "_title"));
                if (title.isEmpty()) {
                    continue;
                }
                String secondary = buildSecondaryText(context, entry);
                String breadcrumb = buildBreadcrumbText(context, entry);
                int score = 0;
                int genericScore = 0;
                int arrangeDelta = 0;
                int matchCount = 0;
                boolean hasNonArrangeMatch = false;
                boolean allGeneric = true;
                List<String> matched = new ArrayList<>(2);
                for (QueryConcept concept : concepts) {
                    if (concept.isArrange) {
                        if (matchesAnyTerm(title, concept.matchTerms)
                                || matchesAnyTerm(secondary, concept.matchTerms)) {
                            arrangeDelta = 2;
                        }
                        continue;
                    }
                    int delta = 0;
                    boolean isLookSection = concept.matchTerms == LOOK_APPEARANCE_GROUP
                            && ("appearance".equalsIgnoreCase(entry.sectionId)
                                    || "navigation".equalsIgnoreCase(entry.sectionId));
                    boolean matchedTitle = matchesAnyTerm(title, concept.matchTerms);
                    if (matchedTitle) {
                        delta = 3;
                    } else if (matchesAnyTerm(secondary, concept.matchTerms)) {
                        delta = concept.isGroup ? 2 : 1;
                    } else if (isLookSection || matchesAnyTerm(breadcrumb, concept.matchTerms)) {
                        delta = 1;
                    }
                    if (delta > 0) {
                        hasNonArrangeMatch = true;
                        if (concept.isGeneric) {
                            if (matchedTitle) {
                                score += delta;
                            } else {
                                genericScore = 1;
                            }
                        } else {
                            score += delta;
                            allGeneric = false;
                        }
                        matchCount++;
                        if (matched.size() < 2) {
                            matched.add(concept.displayTerm);
                        }
                    }
                }
                score += genericScore;
                if (arrangeDelta > 0 && (hasNonArrangeMatch || queryHasAppWord)) {
                    score += arrangeDelta;
                    matchCount++;
                    allGeneric = false;
                }
                if (score > 0) {
                    boolean onlyGeneric = matchCount == 1 && allGeneric;
                    candidates.add(new KeywordCandidate(
                            entry, score, String.join(", ", matched), onlyGeneric));
                }
            }
        }
        candidates.sort((a, b) -> Integer.compare(b.score, a.score));
        return candidates;
    }

    private static boolean isBuiltInFiller(QueryConcept concept) {
        if (BUILTIN_FILLER_WORDS.contains(concept.displayTerm)) {
            return true;
        }
        for (String term : concept.matchTerms) {
            if (BUILTIN_FILLER_WORDS.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBuiltInTitleMatch(
            Context context, String query, BuiltInSettings.Entry entry) {
        String rawTitle = BuiltInSettings.getTitle(context, entry);
        if (rawTitle.isEmpty()) {
            return false;
        }
        String title = normalizeText(rawTitle);
        boolean hasCounted = false;
        for (QueryConcept concept : extractQueryConcepts(query)) {
            if (concept.isArrange || concept.isGeneric || isBuiltInFiller(concept)) {
                continue;
            }
            hasCounted = true;
            if (!matchesAnyTerm(title, concept.matchTerms)) {
                return false;
            }
        }
        return hasCounted;
    }

    private static List<BuiltInResult> scoreBuiltIns(Context context, String query) {
        List<QueryConcept> concepts = extractQueryConcepts(query);
        if (concepts.isEmpty()) {
            return Collections.emptyList();
        }
        int countedConcepts = 0;
        for (QueryConcept concept : concepts) {
            if (!concept.isArrange && !concept.isGeneric && !isBuiltInFiller(concept)) {
                countedConcepts++;
            }
        }
        int requiredCoverage = Math.min(countedConcepts, 2);
        List<BuiltInCandidate> candidates = new ArrayList<>();
        for (BuiltInSettings.Entry entry : BuiltInSettings.ENTRIES) {
            String rawTitle = BuiltInSettings.getTitle(context, entry);
            if (rawTitle.isEmpty()) {
                continue;
            }
            String title = normalizeText(rawTitle);
            String keywords = normalizeText(String.join("\n", entry.keywords));
            int score = 0;
            int genericScore = 0;
            int coveredCount = 0;
            for (QueryConcept concept : concepts) {
                if (concept.isArrange) {
                    continue;
                }
                int delta = 0;
                boolean matchedTitle = matchesAnyTerm(title, concept.matchTerms);
                if (matchedTitle) {
                    delta = 3;
                } else if (matchesAnyTerm(keywords, concept.matchTerms)) {
                    delta = 2;
                }
                if (delta > 0) {
                    if (concept.isGeneric) {
                        if (matchedTitle) {
                            score += delta;
                        } else {
                            genericScore = 1;
                        }
                    } else {
                        score += delta;
                        if (!isBuiltInFiller(concept)) {
                            coveredCount++;
                        }
                    }
                }
            }
            score += genericScore;
            if (score >= 2 && coveredCount >= requiredCoverage) {
                candidates.add(new BuiltInCandidate(entry, score));
            }
        }
        candidates.sort((a, b) -> Integer.compare(b.score, a.score));
        int count = Math.min(MAX_BUILTIN_RESULTS, candidates.size());
        List<BuiltInResult> results = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            results.add(new BuiltInResult(candidates.get(i).entry, null));
        }
        return results;
    }

    private static List<MatchResult> selectTopKeywords(
            Context context, List<KeywordCandidate> scored) {
        if (scored.isEmpty() || scored.get(0).score < 2) {
            return Collections.emptyList();
        }
        int threshold = Math.max(2, scored.get(0).score - 1);
        List<KeywordCandidate> kept = new ArrayList<>();
        for (KeywordCandidate candidate : scored) {
            if (candidate.score >= threshold) {
                kept.add(candidate);
            }
            if (kept.size() >= MAX_RESULTS) {
                break;
            }
        }
        return toMatchResults(context, kept, kept.size(), true);
    }

    private static List<MatchResult> selectMoreKeywords(
            Context context,
            String query,
            List<KeywordCandidate> scored,
            boolean weakOnly) {
        List<KeywordCandidate> candidates = scored != null ? scored : scoreKeywordCandidates(context, query);
        if (candidates.isEmpty()) {
            return Collections.emptyList();
        }
        boolean allowWeak = weakOnly || hasLookConcept(query);
        int minScore = allowWeak ? 1 : 2;
        List<MatchResult> results = new ArrayList<>();
        for (KeywordCandidate candidate : candidates) {
            if (candidate.onlyGeneric || candidate.score < minScore) {
                continue;
            }
            results.add(new MatchResult(candidate.entry, null));
        }
        return results;
    }

    private static boolean hasLookConcept(String query) {
        for (QueryConcept concept : extractQueryConcepts(query)) {
            if (concept.matchTerms == LOOK_APPEARANCE_GROUP) {
                return true;
            }
        }
        return false;
    }

    private static List<MatchResult> toMatchResults(
            Context context, List<KeywordCandidate> candidates, int count, boolean withReason) {
        String reasonTemplate = withReason
                ? BinocularsMods.getString(context, "bin0culars_assistant_reason_match")
                : "";
        List<MatchResult> results = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            KeywordCandidate c = candidates.get(i);
            String reason = null;
            if (withReason && !c.matchedTerms.isEmpty()) {
                reason = !reasonTemplate.isEmpty()
                        ? String.format(Locale.getDefault(), reasonTemplate, c.matchedTerms)
                        : c.matchedTerms;
            }
            results.add(new MatchResult(c.entry, reason));
        }
        return results;
    }

    private static List<QueryConcept> extractQueryConcepts(String query) {
        if (query == null || query.isEmpty()) {
            return Collections.emptyList();
        }
        String[] rawTokens = query.toLowerCase(Locale.ROOT).split("[^\\p{L}]+");
        List<String> tokens = new ArrayList<>(rawTokens.length);
        for (String raw : rawTokens) {
            if (!raw.isEmpty()) {
                tokens.add(raw);
            }
        }
        List<QueryConcept> concepts = new ArrayList<>();
        Set<String[]> seenGroups = new HashSet<>();
        Set<String> seenWords = new HashSet<>();
        int i = 0;
        while (i < tokens.size()) {
            if (i + 1 < tokens.size()) {
                String phrase = tokens.get(i) + " " + tokens.get(i + 1);
                String[] phraseGroup = findConceptGroup(phrase);
                if (phraseGroup != null) {
                    if (seenGroups.add(phraseGroup)) {
                        concepts.add(new QueryConcept(phrase, phraseGroup, true, false, false));
                    }
                    i += 2;
                    continue;
                }
            }
            String word = tokens.get(i);
            i++;
            if (STOP_WORDS.contains(word)) {
                continue;
            }
            if (ARRANGE_TRIGGERS.contains(word)) {
                if (seenGroups.add(ARRANGE_MATCHES)) {
                    concepts.add(new QueryConcept(word, ARRANGE_MATCHES, true, true, false));
                }
                continue;
            }
            String[] wordGroup = findConceptGroup(word);
            if (wordGroup != null) {
                if (seenGroups.add(wordGroup)) {
                    concepts.add(new QueryConcept(word, wordGroup, true, false, false));
                }
            } else if (word.length() >= 3) {
                String singular = word.endsWith("s") && !word.endsWith("ss") && word.length() > 3
                        ? word.substring(0, word.length() - 1)
                        : word;
                if (seenWords.add(singular)) {
                    concepts.add(new QueryConcept(
                            word, new String[]{singular}, false, false, GENERIC_WORDS.contains(singular)));
                }
            }
        }
        return concepts;
    }

    private static String buildBreadcrumbText(Context context, SettingEntry entry) {
        StringBuilder sb = new StringBuilder();
        String sectionTitle = BinocularsMods.getString(context, "bin0culars_section_" + entry.sectionId);
        if (!sectionTitle.isEmpty()) {
            sb.append(sectionTitle);
        }
        if (entry.groupId != null) {
            String groupTitle = BinocularsMods.getString(context, "bin0culars_group_" + entry.groupId);
            if (!groupTitle.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(groupTitle);
            }
        }
        return normalizeText(sb.toString());
    }

    private static String buildSecondaryText(Context context, SettingEntry entry) {
        StringBuilder sb = new StringBuilder();
        String summary = BinocularsMods.getString(context, "bin0culars_" + entry.key + "_summary");
        if (!summary.isEmpty()) {
            sb.append(summary);
        }
        if (entry.customRowClass != null) {
            String customSummary = BinocularsMods.getCustomRowSummary(context, entry);
            if (!customSummary.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(customSummary);
            }
        }
        for (String choiceVal : entry.choiceValues) {
            String label = BinocularsMods.getString(context, "bin0culars_" + entry.key + "_choice_" + choiceVal);
            String effective = !label.isEmpty() ? label : choiceVal;
            if (!effective.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(effective);
            }
        }
        return normalizeText(sb.toString());
    }

    private static String normalizeText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.toLowerCase(Locale.ROOT).replace('-', ' ');
    }

    private static boolean matchesAnyTerm(String normalizedText, String[] terms) {
        if (normalizedText.isEmpty()) {
            return false;
        }
        for (String term : terms) {
            if (matchesWholeTerm(normalizedText, term)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesWholeTerm(String text, String term) {
        int len = term.length();
        if (len == 0) {
            return false;
        }
        int from = 0;
        while (from <= text.length() - len) {
            int idx = text.indexOf(term, from);
            if (idx < 0) {
                return false;
            }
            boolean startOk = idx == 0 || !Character.isLetterOrDigit(text.charAt(idx - 1));
            if (startOk) {
                int end = idx + len;
                if (end == text.length() || !Character.isLetterOrDigit(text.charAt(end))) {
                    return true;
                }
                if (text.charAt(end) == 's'
                        && (end + 1 == text.length() || !Character.isLetterOrDigit(text.charAt(end + 1)))) {
                    return true;
                }
            }
            from = idx + 1;
        }
        return false;
    }

    private static void renderResults(
            AssistantUi ui,
            String query,
            List<MatchResult> matches,
            List<MatchResult> moreMatches,
            List<BuiltInResult> builtIns) {
        if (!ui.isActive() || !query.equals(currentTrimmedQuery(ui.state))) {
            return;
        }
        hideLookingStatus(ui);
        lastQuery = query;
        lastResults = new ArrayList<>(matches);
        lastMoreResults = moreMatches != null ? new ArrayList<>(moreMatches) : Collections.emptyList();
        lastBuiltInResults = builtIns != null ? new ArrayList<>(builtIns) : Collections.emptyList();
        lastOffTopicQuip = null;
        BinocularsMods.renderSearchResults(ui.state, query);
    }

    static Set<String> renderAiResults(DialogState state, LinearLayout container, String query) {
        Set<String> shownKeys = new HashSet<>();
        if (lastOffTopicQuip != null) {
            container.addView(buildOffTopicCard(state, lastOffTopicQuip));
            return shownKeys;
        }

        Context context = state.context;
        List<MatchResult> matches = lastResults != null ? lastResults : Collections.emptyList();
        List<MatchResult> moreMatches = lastMoreResults != null ? lastMoreResults : Collections.emptyList();
        List<BuiltInResult> builtIns = lastBuiltInResults != null ? lastBuiltInResults : Collections.emptyList();

        boolean hasBuiltInTitleMatch = false;
        List<BuiltInResult> orderedBuiltIns = builtIns;
        if (!builtIns.isEmpty()) {
            List<BuiltInResult> titleBuiltIns = new ArrayList<>();
            List<BuiltInResult> otherBuiltIns = new ArrayList<>();
            for (BuiltInResult item : builtIns) {
                if (isBuiltInTitleMatch(context, query, item.entry)) {
                    titleBuiltIns.add(item);
                } else {
                    otherBuiltIns.add(item);
                }
            }
            if (!titleBuiltIns.isEmpty()) {
                hasBuiltInTitleMatch = true;
                orderedBuiltIns = new ArrayList<>(builtIns.size());
                orderedBuiltIns.addAll(titleBuiltIns);
                orderedBuiltIns.addAll(otherBuiltIns);
            }
        }

        if (matches.isEmpty()) {
            if (orderedBuiltIns.isEmpty()) {
                container.addView(buildNoMatchBanner(state, query));
            } else {
                renderBuiltInSection(state, container, orderedBuiltIns);
            }
        } else {
            if (hasBuiltInTitleMatch) {
                renderBuiltInSection(state, container, orderedBuiltIns);
            }

            int rowStartPad = BinocularsMods.dp(context, 16);
            int reasonBottomPad = BinocularsMods.dp(context, 8);
            for (MatchResult match : matches) {
                shownKeys.add(match.entry.key);
                container.addView(BinocularsMods.buildSettingRow(state, match.entry, true));
                if (match.reason != null && !match.reason.isEmpty()) {
                    TextView reasonView = new TextView(context);
                    reasonView.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    ));
                    reasonView.setPaddingRelative(rowStartPad, 0, rowStartPad, reasonBottomPad);
                    reasonView.setText(match.reason);
                    reasonView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    if (state.textColorSecondary != 0) {
                        reasonView.setTextColor(state.textColorSecondary);
                    }
                    container.addView(reasonView);
                }
            }

            if (!hasBuiltInTitleMatch && !orderedBuiltIns.isEmpty()) {
                renderBuiltInSection(state, container, orderedBuiltIns);
            }
        }

        if (!moreMatches.isEmpty()) {
            String moreTitle = BinocularsMods.getString(context, "bin0culars_assistant_more");
            if (!moreTitle.isEmpty()) {
                container.addView(buildSectionHeader(state, moreTitle));
            }
            for (MatchResult extra : moreMatches) {
                shownKeys.add(extra.entry.key);
                container.addView(BinocularsMods.buildSettingRow(state, extra.entry, true));
            }
        }
        return shownKeys;
    }

    static void appendAiFooter(DialogState state, LinearLayout container, String query) {
        if (lastOffTopicQuip != null) {
            Button githubButton = buildGitHubTextButton(
                    state,
                    BinocularsMods.getString(state.context, "bin0culars_assistant_offtopic_github"),
                    query);
            githubButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            if (state.textColorSecondary != 0) {
                githubButton.setTextColor(state.textColorSecondary);
            }
            int sideMargin = BinocularsMods.dp(state.context, 16);
            LinearLayout.LayoutParams btnParams = (LinearLayout.LayoutParams) githubButton.getLayoutParams();
            btnParams.setMarginStart(sideMargin);
            btnParams.setMarginEnd(sideMargin);
            githubButton.setLayoutParams(btnParams);
            container.addView(githubButton);
            return;
        }
        if (lastResults == null || lastResults.isEmpty()) {
            return;
        }
        Context context = state.context;
        int rowStartPad = BinocularsMods.dp(context, 16);
        LinearLayout footer = new LinearLayout(context);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        footerParams.topMargin = BinocularsMods.dp(context, 8);
        footer.setLayoutParams(footerParams);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPaddingRelative(rowStartPad, BinocularsMods.dp(context, 4), rowStartPad, BinocularsMods.dp(context, 8));

        Button requestButton = buildGitHubTextButton(
                state,
                BinocularsMods.getString(context, "bin0culars_assistant_request_other"),
                query);
        footer.addView(requestButton);
        footer.addView(buildGitHubHelpText(state, 0));

        container.addView(footer);
    }

    private static TextView buildSectionHeader(DialogState state, String title) {
        Context context = state.context;
        int rowStartPad = BinocularsMods.dp(context, 16);
        TextView header = new TextView(context);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        headerParams.topMargin = rowStartPad;
        header.setLayoutParams(headerParams);
        header.setText(title);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        if (state.colorAccent != 0) {
            header.setTextColor(state.colorAccent);
        }
        header.setPaddingRelative(rowStartPad, 0, rowStartPad, BinocularsMods.dp(context, 4));
        return header;
    }

    private static void renderBuiltInSection(
            DialogState state, LinearLayout container, List<BuiltInResult> builtIns) {
        Context context = state.context;
        int rowStartPad = BinocularsMods.dp(context, 16);
        String headerTitle = BinocularsMods.getString(context, "bin0culars_assistant_builtin_header");
        if (!headerTitle.isEmpty()) {
            container.addView(buildSectionHeader(state, headerTitle));
        }
        String cdFormat = BinocularsMods.getString(context, "bin0culars_assistant_builtin_open_cd");
        for (BuiltInResult item : builtIns) {
            String title = BuiltInSettings.getTitle(context, item.entry);
            if (title.isEmpty()) {
                continue;
            }
            LinearLayout row = new LinearLayout(context);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            row.setOrientation(LinearLayout.VERTICAL);
            row.setMinimumHeight(BinocularsMods.dp(context, 56));
            row.setPaddingRelative(
                    rowStartPad,
                    BinocularsMods.dp(context, 12),
                    rowStartPad,
                    BinocularsMods.dp(context, 12));
            row.setClickable(true);
            row.setFocusable(true);
            BinocularsMods.applySelectableBackground(
                    context, row, android.R.attr.selectableItemBackground);
            row.setContentDescription(!cdFormat.isEmpty()
                    ? String.format(Locale.getDefault(), cdFormat, title)
                    : title);
            row.setOnClickListener(v -> BuiltInSettings.open(state, item.entry));

            TextView titleView = new TextView(context);
            titleView.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            titleView.setText(title);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            if (state.textColorPrimary != 0) {
                titleView.setTextColor(state.textColorPrimary);
            }
            row.addView(titleView);

            String path = BuiltInSettings.getPath(context, item.entry);
            if (!path.isEmpty()) {
                row.addView(buildSecondaryLine(state, path, 2));
            }
            String does = BuiltInSettings.getDoes(context, item.entry);
            if (!does.isEmpty()) {
                row.addView(buildSecondaryLine(state, does, 2));
            }
            if (item.reason != null && !item.reason.isEmpty()) {
                row.addView(buildSecondaryLine(state, item.reason, 4));
            }
            container.addView(row);
        }
        String helpText = BinocularsMods.getString(context, "bin0culars_assistant_builtin_help");
        if (!helpText.isEmpty()) {
            TextView helpView = buildSecondaryLine(state, helpText, 0);
            helpView.setPaddingRelative(
                    rowStartPad, BinocularsMods.dp(context, 4), rowStartPad, BinocularsMods.dp(context, 8));
            container.addView(helpView);
        }
    }

    private static TextView buildSecondaryLine(DialogState state, String text, int topMarginDp) {
        TextView view = new TextView(state.context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (topMarginDp > 0) {
            params.topMargin = BinocularsMods.dp(state.context, topMarginDp);
        }
        view.setLayoutParams(params);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        if (state.textColorSecondary != 0) {
            view.setTextColor(state.textColorSecondary);
        }
        return view;
    }

    private static void renderOffTopic(AssistantUi ui, String query, String quip) {
        if (!ui.isActive() || !query.equals(currentTrimmedQuery(ui.state))) {
            return;
        }
        hideLookingStatus(ui);
        lastQuery = query;
        lastResults = Collections.emptyList();
        lastMoreResults = Collections.emptyList();
        lastBuiltInResults = Collections.emptyList();
        lastOffTopicQuip = quip;
        BinocularsMods.renderSearchResults(ui.state, query);
    }

    private static LinearLayout buildBannerCard(DialogState state, String titleText) {
        Context context = state.context;
        LinearLayout banner = new LinearLayout(context);
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        int sideMargin = BinocularsMods.dp(context, 16);
        int verticalMargin = BinocularsMods.dp(context, 8);
        bannerParams.setMargins(sideMargin, verticalMargin, sideMargin, verticalMargin);
        banner.setLayoutParams(bannerParams);
        banner.setOrientation(LinearLayout.VERTICAL);
        int pad = BinocularsMods.dp(context, 16);
        banner.setPaddingRelative(pad, pad, pad, pad);
        banner.setBackground(buildTintedBackground(state, 16f, 26));

        if (titleText != null && !titleText.isEmpty()) {
            TextView titleView = new TextView(context);
            titleView.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            titleView.setText(titleText);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            if (state.textColorPrimary != 0) {
                titleView.setTextColor(state.textColorPrimary);
            }
            banner.addView(titleView);
        }
        return banner;
    }

    private static View buildNoMatchBanner(DialogState state, String query) {
        Context context = state.context;
        LinearLayout banner = buildBannerCard(
                state, BinocularsMods.getString(context, "bin0culars_assistant_no_match"));

        Button ctaButton = buildGitHubTextButton(
                state,
                BinocularsMods.getString(context, "bin0culars_assistant_request_cta"),
                query);
        LinearLayout.LayoutParams ctaParams = (LinearLayout.LayoutParams) ctaButton.getLayoutParams();
        ctaParams.topMargin = BinocularsMods.dp(context, 8);
        ctaButton.setLayoutParams(ctaParams);
        banner.addView(ctaButton);

        banner.addView(buildGitHubHelpText(state, BinocularsMods.dp(context, 2)));
        return banner;
    }

    private static View buildOffTopicCard(DialogState state, String quip) {
        Context context = state.context;
        LinearLayout banner = buildBannerCard(state, quip);
        TextView noteView = new TextView(context);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (quip != null && !quip.isEmpty()) {
            noteParams.topMargin = BinocularsMods.dp(context, 6);
        }
        noteView.setLayoutParams(noteParams);
        noteView.setText(BinocularsMods.getString(context, "bin0culars_assistant_offtopic_note"));
        noteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        if (state.textColorSecondary != 0) {
            noteView.setTextColor(state.textColorSecondary);
        }
        banner.addView(noteView);
        return banner;
    }

    private static Button buildGitHubTextButton(DialogState state, String label, String query) {
        Context context = state.context;
        Button button = new Button(context, null, android.R.attr.borderlessButtonStyle);
        button.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        button.setAllCaps(false);
        button.setMinimumHeight(0);
        button.setMinimumWidth(0);
        button.setPaddingRelative(0, BinocularsMods.dp(context, 6), BinocularsMods.dp(context, 8), BinocularsMods.dp(context, 6));
        button.setText(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        if (state.colorAccent != 0) {
            button.setTextColor(state.colorAccent);
        } else if (state.textColorPrimary != 0) {
            button.setTextColor(state.textColorPrimary);
        }
        button.setOnClickListener(v -> openGitHubRequest(state, query));
        return button;
    }

    private static TextView buildGitHubHelpText(DialogState state, int topMarginPx) {
        TextView helpView = new TextView(state.context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = topMarginPx;
        helpView.setLayoutParams(params);
        helpView.setText(BinocularsMods.getString(state.context, "bin0culars_assistant_github_help"));
        helpView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        if (state.textColorSecondary != 0) {
            helpView.setTextColor(state.textColorSecondary);
        }
        return helpView;
    }

    private static void openGitHubRequest(DialogState state, String query) {
        Context context = state.context;
        String title = buildIssueTitle(query);
        String description = buildIssueDescription(context, query);
        Uri uri = Uri.parse(GITHUB_NEW_ISSUE_URL)
                .buildUpon()
                .appendQueryParameter("template", ISSUE_TEMPLATE)
                .appendQueryParameter("title", title)
                .appendQueryParameter("description", description)
                .build();
        startExternalIntent(context, state.activity, new Intent(Intent.ACTION_VIEW, uri));
    }

    static void startExternalIntent(Context context, Activity activity, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        Activity host = activity != null ? activity : findActivity(context);
        try {
            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                host.startActivity(intent);
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        } catch (Exception ignored) {
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) {
                break;
            }
            current = base;
        }
        return null;
    }

    private static String buildIssueTitle(String query) {
        String normalized = query != null ? query.trim().replaceAll("\\s+", " ") : "";
        String full = ISSUE_TITLE_PREFIX + normalized;
        if (full.length() <= MAX_TITLE_LENGTH) {
            return full;
        }
        int limit = MAX_TITLE_LENGTH - 1;
        int space = full.lastIndexOf(' ', limit);
        int cut = space > ISSUE_TITLE_PREFIX.length() ? space : limit;
        return full.substring(0, cut) + "\u2026";
    }

    private static String buildIssueDescription(Context context, String query) {
        String trimmed = query != null ? query.trim() : "";
        String footer = "Asked in the Settings assistant (Reddit "
                + getRedditVersionName(context) + ").";
        return trimmed.isEmpty() ? footer : trimmed + "\n\n" + footer;
    }

    private static String getRedditVersionName(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            String pkg = context.getPackageName();
            PackageInfo info = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(pkg, 0);
            if (info != null && info.versionName != null) {
                return info.versionName;
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private static GradientDrawable buildTintedBackground(
            DialogState state, float cornerDp, int alpha) {
        int base = state.colorAccent != 0 ? state.colorAccent : state.textColorPrimary;
        int tint = base != 0
                ? Color.argb(alpha, Color.red(base), Color.green(base), Color.blue(base))
                : 0x14888888;
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(BinocularsMods.dp(state.context, cornerDp));
        bg.setColor(tint);
        return bg;
    }

    private static Executor mainExecutor(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return context.getMainExecutor();
        }
        return MAIN_HANDLER::post;
    }
}
