package dev.jason.gboardpatches.extension.fastaccessbar;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSwitchDrawables;
import dev.jason.gboardpatches.extension.settings.GboardRestartPendingChanges;

/**
 * High-performance Samsung One UI 8-style per-app picker for Gboard's top Emoji Fast-Access Bar (#61).
 */
public final class GboardFastAccessBarSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final ExecutorService LIST_LOADER = Executors.newSingleThreadExecutor();
    private static final ExecutorService ICON_LOADER = Executors.newFixedThreadPool(2);
    private static final int PAGE_SIZE = 50;

    // Process-lifetime caches so reopening the screen is instant (0ms spinner).
    private static volatile List<AppEntry> cachedApps;
    private static final ConcurrentHashMap<String, Bitmap> ICON_CACHE =
            new ConcurrentHashMap<String, Bitmap>();

    private final Context context;

    public GboardFastAccessBarSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return GboardSettingsText.get(context, R.string.gboard_patches_fast_access_bar_title);
    }

    @Override
    public String getEntrySummary() {
        return GboardFastAccessBarSettings.buildSummary(context);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.BOLT;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host != null && host.getContext() != null ? host.getContext() : context;
        String title = getEntryTitle();
        String toolbarTitle = GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_toolbar_title);
        String badge = "EMOJI BAR";
        boolean stockEnabled = GboardFastAccessBarSettings.isStockFastAccessBarEnabled(ctx);
        String summary = stockEnabled
                ? GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_summary)
                : GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_summary_disabled);

        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<GboardPatchesSettingsContract.Row>();
        rows.add(new GboardPatchesSettingsContract.CustomViewRow(AppPickerView::new));

        return new GboardPatchesSettingsContract.Screen(
                toolbarTitle,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(null, rows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT,
                null);
    }

    private static final class AppEntry {
        final String packageName;
        final String label;
        final String labelLower;
        final String pkgLower;
        final boolean isSystem;
        final ResolveInfo launcherInfo;
        final ApplicationInfo appInfo;

        AppEntry(String packageName, String label, boolean isSystem,
                ResolveInfo launcherInfo, ApplicationInfo appInfo) {
            this.packageName = packageName;
            this.label = label;
            this.labelLower = label.toLowerCase(Locale.ROOT);
            this.pkgLower = packageName.toLowerCase(Locale.ROOT);
            this.isSystem = isSystem;
            this.launcherInfo = launcherInfo;
            this.appInfo = appInfo;
        }
    }

    /**
     * Ultra-lightweight single-pass One UI 8 switch View.
     */
    private static final class OneUiSwitchView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final float density;
        private final int onTrackColor;
        private final int offTrackColor;
        private boolean checked;
        private float progress;
        private ValueAnimator animator;

        OneUiSwitchView(Context ctx, int onTrackColor, int offTrackColor, boolean initialChecked) {
            super(ctx);
            this.density = ctx.getResources().getDisplayMetrics().density;
            this.onTrackColor = onTrackColor;
            this.offTrackColor = offTrackColor;
            this.checked = initialChecked;
            this.progress = initialChecked ? 1f : 0f;
            setClickable(false);
            setFocusable(false);
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean next, boolean animate) {
            if (this.checked == next) {
                return;
            }
            this.checked = next;
            if (animator != null) {
                animator.cancel();
            }
            float target = next ? 1f : 0f;
            if (!animate || !isAttachedToWindow()) {
                progress = target;
                invalidate();
                return;
            }
            animator = ValueAnimator.ofFloat(progress, target);
            animator.setDuration(150L);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(a -> {
                progress = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = Math.round(GboardPatchesSwitchDrawables.TRACK_WIDTH_DP * density);
            int h = Math.round(GboardPatchesSwitchDrawables.TRACK_HEIGHT_DP * density);
            setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float trackH = Math.min(h, GboardPatchesSwitchDrawables.TRACK_HEIGHT_DP * density);
            float top = (h - trackH) / 2f;
            trackRect.set(0f, top, w, top + trackH);
            float trackRadius = trackH / 2f;

            paint.setColor(blend(offTrackColor, onTrackColor, progress));
            canvas.drawRoundRect(trackRect, trackRadius, trackRadius, paint);

            float inset = GboardPatchesSwitchDrawables.THUMB_INSET_DP * density;
            float thumbR = GboardPatchesSwitchDrawables.THUMB_RADIUS_DP * density;
            float minCx = inset + thumbR;
            float maxCx = w - inset - thumbR;
            float cx = minCx + ((maxCx - minCx) * progress);
            float cy = h / 2f;

            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx, cy, thumbR, paint);
        }

        private static int blend(int from, int to, float fraction) {
            float c = Math.max(0f, Math.min(1f, fraction));
            float inv = 1f - c;
            return Color.argb(
                    Math.round((Color.alpha(from) * inv) + (Color.alpha(to) * c)),
                    Math.round((Color.red(from) * inv) + (Color.red(to) * c)),
                    Math.round((Color.green(from) * inv) + (Color.green(to) * c)),
                    Math.round((Color.blue(from) * inv) + (Color.blue(to) * c)));
        }
    }

    private static Bitmap drawableToBitmap(Drawable drawable, int sizePx) {
        if (drawable == null || sizePx <= 0) {
            return null;
        }
        try {
            Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            drawable.setBounds(0, 0, sizePx, sizePx);
            drawable.draw(canvas);
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class AppPickerView extends LinearLayout {
        private final GboardPatchesSettingsContract.FeatureHost host;
        private final boolean dark;
        private final boolean stockEnabled;
        private final int cardBg;
        private final int dividerColor;
        private final int pillBg;
        private final int accent;
        private final int accentSoft;
        private final int offTrackColor;
        private final int textPrimary;
        private final int textSecondary;
        private final int rippleColor;

        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private final List<AppEntry> allApps = new ArrayList<AppEntry>();
        private final Rect visibleFrame = new Rect();
        private ViewTreeObserver.OnGlobalLayoutListener keyboardListener;
        private boolean keyboardVisible = false;

        private LinearLayout modeCard;
        private TextView tabAllExcept;
        private TextView tabOnlySelected;
        private TextView statusLabel;
        private TextView chipSystem;
        private TextView chipClear;
        private TextView resultCountChip;
        private TextView applyBtn;
        private LinearLayout searchRow;
        private EditText searchInput;
        private View clearSearchBtn;
        private TextView doneSearchBtn;
        private ProgressBar loadingBar;
        private TextView emptyLabel;
        private LinearLayout listCard;
        private LinearLayout listContainer;
        private TextView loadMoreBtn;

        private String query = "";
        private boolean loaded = false;
        private int visibleLimit = PAGE_SIZE;

        AppPickerView(GboardPatchesSettingsContract.FeatureHost host) {
            super(host.getContext());
            this.host = host;
            Context ctx = getContext();
            int nightMask = ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            this.dark = nightMask == Configuration.UI_MODE_NIGHT_YES;
            this.stockEnabled = GboardFastAccessBarSettings.isStockFastAccessBarEnabled(ctx);

            this.cardBg = dark ? Color.parseColor("#1D1F24") : Color.parseColor("#FFFFFF");
            this.dividerColor = dark ? Color.parseColor("#2B2F38") : Color.parseColor("#ECEFF5");
            this.pillBg = dark ? Color.parseColor("#262A32") : Color.parseColor("#F0F3F9");
            // Official Samsung One UI Blue across switches, tabs, chips, and cursor.
            this.accent = dark
                    ? GboardPatchesSwitchDrawables.ONE_UI_BLUE_DARK
                    : GboardPatchesSwitchDrawables.ONE_UI_BLUE_LIGHT;
            this.accentSoft = dark ? Color.parseColor("#1C3454") : Color.parseColor("#E3F0FF");
            this.offTrackColor = dark
                    ? GboardPatchesSwitchDrawables.OFF_TRACK_DARK
                    : GboardPatchesSwitchDrawables.OFF_TRACK_LIGHT;
            this.textPrimary = dark ? Color.parseColor("#F1F3F6") : Color.parseColor("#1A1C20");
            this.textSecondary = dark ? Color.parseColor("#9AA3B2") : Color.parseColor("#5F6775");
            this.rippleColor = dark ? Color.parseColor("#2AFFFFFF") : Color.parseColor("#14000000");

            setOrientation(VERTICAL);
            setLayoutParams(new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            setPadding(0, dp(2), 0, dp(88));

            if (!stockEnabled) {
                buildDisabledNotice(ctx);
            }
            buildModeCard(ctx);
            buildApplyBanner(ctx);
            buildSearchAndChips(ctx);
            buildListArea(ctx);
            updateModeUi();
            observeRestartState(ctx);

            if (!stockEnabled) {
                setControlsEnabled(false);
            }
            loadAppsFast();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (keyboardListener == null) {
                keyboardListener = () -> {
                    try {
                        View root = getRootView();
                        if (root == null) return;
                        root.getWindowVisibleDisplayFrame(visibleFrame);
                        int screenH = root.getHeight();
                        int keypadH = screenH - visibleFrame.bottom;
                        boolean nowVisible = keypadH > screenH * 0.16f;
                        if (nowVisible != keyboardVisible) {
                            keyboardVisible = nowVisible;
                            doneSearchBtn.setVisibility(nowVisible ? View.VISIBLE : View.GONE);
                            if (nowVisible && searchInput.hasFocus()) {
                                scrollSearchToTop();
                            } else if (!nowVisible && searchInput.hasFocus()) {
                                searchInput.clearFocus();
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                };
                getViewTreeObserver().addOnGlobalLayoutListener(keyboardListener);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            if (keyboardListener != null) {
                try {
                    getViewTreeObserver().removeOnGlobalLayoutListener(keyboardListener);
                } catch (Throwable ignored) {
                }
                keyboardListener = null;
            }
            super.onDetachedFromWindow();
        }

        private void buildDisabledNotice(Context ctx) {
            LinearLayout notice = new LinearLayout(ctx);
            notice.setOrientation(VERTICAL);
            notice.setPadding(dp(16), dp(14), dp(16), dp(14));
            int bg = dark ? Color.parseColor("#2A251A") : Color.parseColor("#FFF8E6");
            notice.setBackground(rounded(bg, 0, dp(22)));
            LayoutParams lp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(12);
            addView(notice, lp);

            TextView text = new TextView(ctx);
            text.setText(GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_disabled_banner));
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            text.setTextColor(dark ? Color.parseColor("#F5D791") : Color.parseColor("#7A5600"));
            notice.addView(text);
        }

        private void buildModeCard(Context ctx) {
            modeCard = new LinearLayout(ctx);
            modeCard.setOrientation(VERTICAL);
            modeCard.setPadding(dp(16), dp(14), dp(16), dp(14));
            modeCard.setBackground(rounded(cardBg, 0, dp(22)));
            LayoutParams cardLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(12);
            addView(modeCard, cardLp);

            LinearLayout tabs = new LinearLayout(ctx);
            tabs.setOrientation(HORIZONTAL);
            tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
            tabs.setBackground(rounded(pillBg, 0, dp(16)));
            modeCard.addView(tabs, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            tabAllExcept = makeTab(ctx, GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_mode_all_except));
            tabAllExcept.setOnClickListener(v -> {
                if (!stockEnabled) return;
                if (!GboardFastAccessBarSettings.MODE_ALL_EXCEPT.equals(
                        GboardFastAccessBarSettings.getMode(ctx))) {
                    GboardFastAccessBarSettings.setMode(ctx, GboardFastAccessBarSettings.MODE_ALL_EXCEPT);
                    visibleLimit = PAGE_SIZE;
                    markDirty();
                    updateModeUi();
                    renderList();
                }
            });
            tabs.addView(tabAllExcept, new LayoutParams(0, dp(38), 1f));

            tabOnlySelected = makeTab(ctx, GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_mode_only_selected));
            tabOnlySelected.setOnClickListener(v -> {
                if (!stockEnabled) return;
                if (!GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(
                        GboardFastAccessBarSettings.getMode(ctx))) {
                    GboardFastAccessBarSettings.setMode(ctx, GboardFastAccessBarSettings.MODE_ONLY_SELECTED);
                    visibleLimit = PAGE_SIZE;
                    markDirty();
                    updateModeUi();
                    renderList();
                }
            });
            tabs.addView(tabOnlySelected, new LayoutParams(0, dp(38), 1f));

            statusLabel = new TextView(ctx);
            statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            statusLabel.setTextColor(textSecondary);
            LayoutParams stLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            stLp.topMargin = dp(10);
            stLp.leftMargin = dp(4);
            stLp.rightMargin = dp(4);
            modeCard.addView(statusLabel, stLp);
        }

        private void buildApplyBanner(Context ctx) {
            applyBtn = new TextView(ctx);
            applyBtn.setText(GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_apply));
            applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            applyBtn.setTypeface(Typeface.DEFAULT_BOLD);
            applyBtn.setTextColor(Color.WHITE);
            applyBtn.setGravity(Gravity.CENTER);
            applyBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
            applyBtn.setBackground(ripple(rounded(accent, 0, dp(22)), rippleColor));
            applyBtn.setVisibility(View.GONE);
            applyBtn.setOnClickListener(v -> {
                applyBtn.setVisibility(View.GONE);
                GboardPatchesSettingsContract.requestTargetRestart(host);
            });
            LayoutParams lp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(12);
            addView(applyBtn, lp);
        }

        private void buildSearchAndChips(Context ctx) {
            searchRow = new LinearLayout(ctx);
            searchRow.setOrientation(HORIZONTAL);
            searchRow.setGravity(Gravity.CENTER_VERTICAL);
            searchRow.setPadding(dp(14), dp(2), dp(8), dp(2));
            searchRow.setBackground(rounded(cardBg, 0, dp(24)));
            LayoutParams sLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            sLp.bottomMargin = dp(10);
            addView(searchRow, sLp);

            ImageView icon = new ImageView(ctx);
            icon.setImageResource(android.R.drawable.ic_menu_search);
            icon.setColorFilter(textSecondary);
            LayoutParams icLp = new LayoutParams(dp(20), dp(20));
            icLp.rightMargin = dp(8);
            searchRow.addView(icon, icLp);

            searchInput = new EditText(ctx);
            searchInput.setBackground(null);
            searchInput.setSingleLine(true);
            searchInput.setCursorVisible(true);
            searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            searchInput.setTextColor(textPrimary);
            searchInput.setHintTextColor(textSecondary);
            searchInput.setHighlightColor(accentSoft);
            searchInput.setHint(GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_search_hint));
            // Crisp visible Samsung One UI blue cursor in both dark and light modes.
            if (Build.VERSION.SDK_INT >= 29) {
                GradientDrawable cursor = new GradientDrawable();
                cursor.setShape(GradientDrawable.RECTANGLE);
                cursor.setColor(accent);
                cursor.setSize(dp(2), dp(20));
                searchInput.setTextCursorDrawable(cursor);
            }
            searchInput.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    scrollSearchToTop();
                }
            });
            searchInput.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE) {
                    searchInput.clearFocus();
                    hideKeyboard();
                    return true;
                }
                return false;
            });
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    query = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                    visibleLimit = PAGE_SIZE;
                    clearSearchBtn.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                    renderList();
                    if (!query.isEmpty()) {
                        scrollSearchToTop();
                    }
                }
            });
            searchRow.addView(searchInput, new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

            TextView xBtn = new TextView(ctx);
            xBtn.setText("×");
            xBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            xBtn.setTextColor(textSecondary);
            xBtn.setGravity(Gravity.CENTER);
            xBtn.setVisibility(View.GONE);
            xBtn.setOnClickListener(v -> searchInput.setText(""));
            clearSearchBtn = xBtn;
            searchRow.addView(xBtn, new LayoutParams(dp(34), dp(34)));

            doneSearchBtn = new TextView(ctx);
            doneSearchBtn.setText(GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_done));
            doneSearchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            doneSearchBtn.setTypeface(Typeface.DEFAULT_BOLD);
            doneSearchBtn.setTextColor(accent);
            doneSearchBtn.setGravity(Gravity.CENTER);
            doneSearchBtn.setPadding(dp(10), 0, dp(10), 0);
            doneSearchBtn.setVisibility(View.GONE);
            doneSearchBtn.setOnClickListener(v -> {
                searchInput.clearFocus();
                hideKeyboard();
            });
            searchRow.addView(doneSearchBtn, new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

            LinearLayout chips = new LinearLayout(ctx);
            chips.setOrientation(HORIZONTAL);
            chips.setGravity(Gravity.CENTER_VERTICAL);
            LayoutParams cLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.bottomMargin = dp(12);
            addView(chips, cLp);

            chipSystem = makeChip(ctx, GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_chip_system));
            chipSystem.setOnClickListener(v -> {
                if (!stockEnabled) return;
                boolean next = !GboardFastAccessBarSettings.isShowSystemApps(ctx);
                GboardFastAccessBarSettings.setShowSystemApps(ctx, next);
                visibleLimit = PAGE_SIZE;
                updateChipsUi();
                renderList();
            });
            LayoutParams sysLp = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
            sysLp.rightMargin = dp(8);
            chips.addView(chipSystem, sysLp);

            chipClear = makeChip(ctx, GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_chip_reset));
            chipClear.setOnClickListener(v -> {
                if (!stockEnabled) return;
                String mode = GboardFastAccessBarSettings.getMode(ctx);
                if (GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(mode)) {
                    GboardFastAccessBarSettings.setAllowedPackages(ctx, Collections.emptySet());
                } else {
                    GboardFastAccessBarSettings.setExcludedPackages(ctx, Collections.emptySet());
                }
                markDirty();
                updateModeUi();
                renderList();
            });
            LayoutParams clrLp = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
            clrLp.rightMargin = dp(8);
            chips.addView(chipClear, clrLp);

            resultCountChip = makeChip(ctx, "");
            resultCountChip.setTextColor(textSecondary);
            resultCountChip.setVisibility(View.GONE);
            chips.addView(resultCountChip, new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

            updateChipsUi();
        }

        private void buildListArea(Context ctx) {
            listCard = new LinearLayout(ctx);
            listCard.setOrientation(VERTICAL);
            listCard.setBackground(rounded(cardBg, 0, dp(22)));
            addView(listCard, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout loadingWrap = new FrameLayout(ctx);
            loadingBar = new ProgressBar(ctx);
            FrameLayout.LayoutParams pbLp = new FrameLayout.LayoutParams(
                    dp(28), dp(28), Gravity.CENTER);
            pbLp.topMargin = dp(24);
            pbLp.bottomMargin = dp(24);
            loadingWrap.addView(loadingBar, pbLp);
            listCard.addView(loadingWrap, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            emptyLabel = new TextView(ctx);
            emptyLabel.setText(GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_empty));
            emptyLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            emptyLabel.setTextColor(textSecondary);
            emptyLabel.setGravity(Gravity.CENTER);
            emptyLabel.setPadding(dp(16), dp(28), dp(16), dp(28));
            emptyLabel.setVisibility(View.GONE);
            listCard.addView(emptyLabel, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            listContainer = new LinearLayout(ctx);
            listContainer.setOrientation(VERTICAL);
            listCard.addView(listContainer, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            loadMoreBtn = new TextView(ctx);
            loadMoreBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            loadMoreBtn.setTypeface(Typeface.DEFAULT_BOLD);
            loadMoreBtn.setTextColor(accent);
            loadMoreBtn.setGravity(Gravity.CENTER);
            loadMoreBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
            loadMoreBtn.setVisibility(View.GONE);
            loadMoreBtn.setOnClickListener(v -> {
                visibleLimit += PAGE_SIZE;
                renderList();
            });
            listCard.addView(loadMoreBtn, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        private void setControlsEnabled(boolean enabled) {
            float alpha = enabled ? 1f : 0.48f;
            modeCard.setAlpha(alpha);
            searchRow.setAlpha(alpha);
            chipSystem.setAlpha(alpha);
            chipClear.setAlpha(alpha);
            listCard.setAlpha(alpha);
            searchInput.setEnabled(enabled);
            tabAllExcept.setEnabled(enabled);
            tabOnlySelected.setEnabled(enabled);
            chipSystem.setEnabled(enabled);
            chipClear.setEnabled(enabled);
        }

        private void scrollSearchToTop() {
            mainHandler.postDelayed(() -> {
                try {
                    ViewParent parent = getParent();
                    while (parent != null) {
                        if (parent instanceof ScrollView) {
                            ScrollView sv = (ScrollView) parent;
                            int[] locSearch = new int[2];
                            int[] locScroll = new int[2];
                            searchRow.getLocationInWindow(locSearch);
                            sv.getLocationInWindow(locScroll);
                            int targetY = Math.max(0, sv.getScrollY() + (locSearch[1] - locScroll[1]) - dp(10));
                            sv.smoothScrollTo(0, targetY);
                            return;
                        }
                        parent = parent.getParent();
                    }
                } catch (Throwable ignored) {
                }
            }, 90L);
        }

        private void hideKeyboard() {
            try {
                InputMethodManager imm = (InputMethodManager) getContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null && searchInput != null) {
                    imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
                }
            } catch (Throwable ignored) {
            }
        }

        private void observeRestartState(Context ctx) {
            try {
                Locale loc = Locale.getDefault();
                String tag = loc != null ? loc.toLanguageTag() : "";
                GboardRestartPendingChanges.observe(
                        "fast_access_bar_policy",
                        GboardFastAccessBarSettings.buildRestartStateToken(ctx),
                        tag);
            } catch (Throwable ignored) {
            }
        }

        private void markDirty() {
            observeRestartState(getContext());
            if (applyBtn != null) {
                applyBtn.setVisibility(View.VISIBLE);
            }
        }

        private void updateModeUi() {
            Context ctx = getContext();
            boolean onlySelected = GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(
                    GboardFastAccessBarSettings.getMode(ctx));

            styleTab(tabAllExcept, !onlySelected);
            styleTab(tabOnlySelected, onlySelected);

            if (onlySelected) {
                int count = GboardFastAccessBarSettings.getAllowedPackages(ctx).size();
                statusLabel.setText(count == 0
                        ? GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_status_only_none)
                        : GboardSettingsText.format(ctx, R.string.gboard_patches_fast_access_bar_status_only_count, count));
            } else {
                int excluded = GboardFastAccessBarSettings.getExcludedPackages(ctx).size();
                statusLabel.setText(excluded == 0
                        ? GboardSettingsText.get(ctx, R.string.gboard_patches_fast_access_bar_status_all)
                        : GboardSettingsText.format(ctx, R.string.gboard_patches_fast_access_bar_status_all_except, excluded));
            }
        }

        private void updateChipsUi() {
            Context ctx = getContext();
            boolean showSys = GboardFastAccessBarSettings.isShowSystemApps(ctx);
            chipSystem.setBackground(rounded(showSys ? accentSoft : cardBg, 0, dp(17)));
            chipSystem.setTextColor(showSys ? accent : textSecondary);
            chipSystem.setTypeface(showSys ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);

            chipClear.setBackground(rounded(cardBg, 0, dp(17)));
            chipClear.setTextColor(textSecondary);
        }

        private void loadAppsFast() {
            // Instant 0ms render from in-memory cache when reopening the screen.
            List<AppEntry> cached = cachedApps;
            if (cached != null && !cached.isEmpty()) {
                allApps.clear();
                allApps.addAll(cached);
                loaded = true;
                loadingBar.setVisibility(View.GONE);
                renderList();
                return;
            }

            final Context appCtx = getContext().getApplicationContext() != null
                    ? getContext().getApplicationContext()
                    : getContext();
            LIST_LOADER.execute(() -> {
                List<AppEntry> result = new ArrayList<AppEntry>();
                try {
                    PackageManager pm = appCtx.getPackageManager();
                    Set<String> seen = new HashSet<String>();
                    String selfPkg = appCtx.getPackageName();

                    // Phase 1: Metadata ONLY (no icon decoding) -> finishes in < 200ms!
                    Intent mainIntent = new Intent(Intent.ACTION_MAIN);
                    mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
                    List<ResolveInfo> launchers = pm.queryIntentActivities(mainIntent, 0);
                    if (launchers != null) {
                        for (ResolveInfo ri : launchers) {
                            if (ri == null || ri.activityInfo == null) continue;
                            String pkg = ri.activityInfo.packageName;
                            if (TextUtils.isEmpty(pkg) || pkg.equals(selfPkg) || !seen.add(pkg)) {
                                continue;
                            }
                            CharSequence rawLabel = null;
                            try { rawLabel = ri.loadLabel(pm); } catch (Throwable ignored) {}
                            String label = rawLabel != null && rawLabel.length() > 0
                                    ? rawLabel.toString() : pkg;
                            result.add(new AppEntry(pkg, label, false, ri, null));
                        }
                    }

                    List<ApplicationInfo> installed = pm.getInstalledApplications(0);
                    if (installed != null) {
                        for (ApplicationInfo info : installed) {
                            if (info == null || TextUtils.isEmpty(info.packageName)
                                    || info.packageName.equals(selfPkg)
                                    || !seen.add(info.packageName)) {
                                continue;
                            }
                            boolean isSystem = (info.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                                    && (info.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
                            CharSequence rawLabel = null;
                            try { rawLabel = info.loadLabel(pm); } catch (Throwable ignored) {}
                            String label = rawLabel != null && rawLabel.length() > 0
                                    ? rawLabel.toString() : info.packageName;
                            result.add(new AppEntry(info.packageName, label, isSystem, null, info));
                        }
                    }

                    Collator collator = Collator.getInstance(Locale.getDefault());
                    collator.setStrength(Collator.PRIMARY);
                    Collections.sort(result, new Comparator<AppEntry>() {
                        @Override
                        public int compare(AppEntry a, AppEntry b) {
                            int c = collator.compare(a.label, b.label);
                            return c != 0 ? c : a.packageName.compareTo(b.packageName);
                        }
                    });
                } catch (Throwable ignored) {
                }

                cachedApps = Collections.unmodifiableList(result);
                mainHandler.post(() -> {
                    allApps.clear();
                    allApps.addAll(result);
                    loaded = true;
                    loadingBar.setVisibility(View.GONE);
                    renderList();
                });
            });
        }

        private void renderList() {
            if (!loaded) {
                return;
            }
            Context ctx = getContext();
            boolean showSystem = GboardFastAccessBarSettings.isShowSystemApps(ctx);
            boolean onlySelected = GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(
                    GboardFastAccessBarSettings.getMode(ctx));
            Set<String> overrides = onlySelected
                    ? GboardFastAccessBarSettings.getAllowedPackages(ctx)
                    : GboardFastAccessBarSettings.getExcludedPackages(ctx);

            List<AppEntry> pinned = new ArrayList<AppEntry>();
            List<AppEntry> others = new ArrayList<AppEntry>();
            for (AppEntry entry : allApps) {
                boolean isOverridden = overrides.contains(entry.packageName);
                if (entry.isSystem && !showSystem && !isOverridden && query.isEmpty()) {
                    continue;
                }
                if (!query.isEmpty()
                        && !entry.labelLower.contains(query)
                        && !entry.pkgLower.contains(query)) {
                    continue;
                }
                if (isOverridden) {
                    pinned.add(entry);
                } else {
                    others.add(entry);
                }
            }

            int total = pinned.size() + others.size();
            if (!query.isEmpty()) {
                resultCountChip.setText(GboardSettingsText.format(ctx, R.string.gboard_patches_fast_access_bar_found_count, total));
                resultCountChip.setVisibility(View.VISIBLE);
            } else {
                resultCountChip.setVisibility(View.GONE);
            }

            listContainer.removeAllViews();
            if (total == 0) {
                emptyLabel.setVisibility(View.VISIBLE);
                loadMoreBtn.setVisibility(View.GONE);
                return;
            }
            emptyLabel.setVisibility(View.GONE);

            List<AppEntry> combined = new ArrayList<AppEntry>(total);
            combined.addAll(pinned);
            combined.addAll(others);

            int showCount = query.isEmpty() ? Math.min(total, visibleLimit) : total;
            for (int i = 0; i < showCount; i++) {
                listContainer.addView(createAppRow(ctx, combined.get(i)));
                if (i < showCount - 1) {
                    View divider = new View(ctx);
                    divider.setBackgroundColor(dividerColor);
                    LayoutParams dvLp = new LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2));
                    dvLp.leftMargin = dp(68);
                    dvLp.rightMargin = dp(16);
                    listContainer.addView(divider, dvLp);
                }
            }

            int remaining = total - showCount;
            if (remaining > 0) {
                loadMoreBtn.setText(GboardSettingsText.format(ctx, R.string.gboard_patches_fast_access_bar_show_more, remaining));
                loadMoreBtn.setVisibility(View.VISIBLE);
            } else {
                loadMoreBtn.setVisibility(View.GONE);
            }
        }

        private View createAppRow(Context ctx, AppEntry entry) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(11), dp(16), dp(11));
            row.setLayoutParams(new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            ImageView iconView = new ImageView(ctx);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iconView.setTag(entry.packageName);
            Bitmap cachedIcon = ICON_CACHE.get(entry.packageName);
            if (cachedIcon != null) {
                iconView.setImageBitmap(cachedIcon);
            } else {
                iconView.setImageResource(android.R.drawable.sym_def_app_icon);
                final int iconSizePx = dp(38);
                final Context appCtx = ctx.getApplicationContext() != null
                        ? ctx.getApplicationContext() : ctx;
                ICON_LOADER.execute(() -> {
                    Bitmap decoded = ICON_CACHE.get(entry.packageName);
                    if (decoded == null) {
                        try {
                            PackageManager pm = appCtx.getPackageManager();
                            Drawable dr = entry.launcherInfo != null
                                    ? entry.launcherInfo.loadIcon(pm)
                                    : (entry.appInfo != null ? entry.appInfo.loadIcon(pm) : null);
                            decoded = drawableToBitmap(dr, iconSizePx);
                            if (decoded != null) {
                                ICON_CACHE.put(entry.packageName, decoded);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    final Bitmap finalBmp = decoded;
                    if (finalBmp != null) {
                        mainHandler.post(() -> {
                            if (entry.packageName.equals(iconView.getTag())) {
                                iconView.setImageBitmap(finalBmp);
                            }
                        });
                    }
                });
            }
            LayoutParams icLp = new LayoutParams(dp(38), dp(38));
            icLp.rightMargin = dp(14);
            row.addView(iconView, icLp);

            LinearLayout texts = new LinearLayout(ctx);
            texts.setOrientation(VERTICAL);
            row.addView(texts, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView title = new TextView(ctx);
            title.setText(entry.label);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            title.setTextColor(textPrimary);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            title.setMaxLines(1);
            title.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(title);

            TextView pkg = new TextView(ctx);
            pkg.setText(entry.packageName);
            pkg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            pkg.setTextColor(textSecondary);
            pkg.setMaxLines(1);
            pkg.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(pkg);

            boolean enabled = GboardFastAccessBarSettings.isAppEnabled(ctx, entry.packageName);
            OneUiSwitchView toggle = new OneUiSwitchView(ctx, accent, offTrackColor, enabled);
            LayoutParams swLp = new LayoutParams(
                    dp(GboardPatchesSwitchDrawables.TRACK_WIDTH_DP),
                    dp(GboardPatchesSwitchDrawables.TRACK_HEIGHT_DP));
            swLp.leftMargin = dp(12);
            row.addView(toggle, swLp);

            row.setEnabled(stockEnabled);
            row.setOnClickListener(v -> {
                if (!stockEnabled) {
                    return;
                }
                boolean next = !toggle.isChecked();
                toggle.setChecked(next, true);
                GboardFastAccessBarSettings.setAppEnabled(ctx, entry.packageName, next);
                markDirty();
                updateModeUi();
            });

            return row;
        }

        private TextView makeTab(Context ctx, String text) {
            TextView tv = new TextView(ctx);
            tv.setText(text);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tv.setGravity(Gravity.CENTER);
            tv.setMaxLines(1);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            return tv;
        }

        private void styleTab(TextView tv, boolean active) {
            if (active) {
                tv.setBackground(rounded(cardBg, 0, dp(12)));
                tv.setTextColor(accent);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                tv.setBackground(null);
                tv.setTextColor(textSecondary);
                tv.setTypeface(Typeface.DEFAULT);
            }
        }

        private TextView makeChip(Context ctx, String text) {
            TextView tv = new TextView(ctx);
            tv.setText(text);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(14), 0, dp(14), 0);
            return tv;
        }

        private GradientDrawable rounded(int fill, int stroke, int radiusPx) {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(fill);
            gd.setCornerRadius(radiusPx);
            if (stroke != 0) {
                gd.setStroke(Math.max(1, dp(1)), stroke);
            }
            return gd;
        }

        private Drawable ripple(Drawable content, int color) {
            return new RippleDrawable(ColorStateList.valueOf(color), content, null);
        }

        private int dp(int value) {
            return Math.round(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
        }
    }
}
