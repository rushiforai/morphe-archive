package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Bottom sheet for searching and selecting a post location. */
final class ComposeLocationSheet {

    interface Listener {
        /** Invoked with the selected place, or {@code null} to clear location. */
        void onPlaceSelected(BackendTypes.PlaceItem place);
    }

    private static final String TAG = "F4THarpyLocation";
    private static final String OVERLAY_TAG = "f4t_compose_location_sheet";
    private static final int SCRIM_COLOR = 0x99000000;
    private static final long SEARCH_DEBOUNCE_MS = 300L;

    private final Activity activity;
    private final HarpyTheme theme;
    private final BackendTypes.PlaceItem currentPlace;
    private final Listener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final HarpyOverlays.OverlayFrame overlay;
    private final View scrim;
    private final LinearLayout panel;
    private LinearLayout searchBox;
    private EditText searchInput;
    private ImageView clearButton;
    private ListView placeList;
    private PlaceAdapter adapter;
    private LinearLayout loadingBox;
    private TextView emptyView;
    private ErrorRetryView errorView;

    private final List<BackendTypes.PlaceItem> places = new ArrayList<>();
    private String lastQuery = "";
    private int requestGen;
    private boolean dismissed;

    private final Runnable pendingSearch = new Runnable() {
        @Override
        public void run() {
            if (dismissed || searchInput == null) return;
            String q = searchInput.getText() != null ? searchInput.getText().toString().trim() : "";
            runSearch(q);
        }
    };

    private ComposeLocationSheet(Activity activity, HarpyTheme theme,
                                 BackendTypes.PlaceItem currentPlace, Listener listener) {
        this.activity = activity;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.currentPlace = currentPlace;
        this.listener = listener;

        overlay = new HarpyOverlays.OverlayFrame(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.cancelable = true;
        overlay.dismissAction = new Runnable() {
            @Override
            public void run() {
                dismiss();
            }
        };
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    dismiss();
                    return true;
                }
                return false;
            }
        });

        scrim = new View(activity);
        scrim.setBackgroundColor(SCRIM_COLOR);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(8), 0, resolveNavBarHeight() + dp(12));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(this.theme.solidCard1);
        float radius = dp(12);
        panelBg.setCornerRadii(new float[]{radius, radius, radius, radius, 0f, 0f, 0f, 0f});
        panel.setBackground(panelBg);

        panel.addView(buildHandle());
        panel.addView(buildHeader());
        panel.addView(buildSearchRow());

        if (currentPlace != null) {
            panel.addView(buildRemoveRow());
        }

        panel.addView(buildResultsArea());

        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
    }

    static void show(Activity activity, HarpyTheme theme,
                     BackendTypes.PlaceItem currentPlace, Listener listener) {
        if (activity == null || listener == null) return;
        if (activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;
        ComposeLocationSheet sheet = new ComposeLocationSheet(
                activity, theme, currentPlace, listener);
        sheet.attach(decor);
    }

    private void attach(ViewGroup decor) {
        decor.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.requestFocus();
        if (theme.performanceMode) {
            return;
        }
        int fallbackHeight = activity.getResources().getDisplayMetrics().heightPixels;
        scrim.setAlpha(0f);
        panel.setTranslationY(fallbackHeight);
        panel.post(new Runnable() {
            @Override
            public void run() {
                if (dismissed) return;
                int height = panel.getHeight();
                float start = height > 0 ? height : panel.getTranslationY();
                panel.setTranslationY(start);
                panel.animate().translationY(0f).setDuration(250L)
                        .setInterpolator(new DecelerateInterpolator()).start();
                scrim.animate().alpha(1f).setDuration(180L).start();
            }
        });
    }

    private View buildHandle() {
        View handle = new View(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        bg.setCornerRadius(dp(2));
        handle.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(50), dp(4));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dp(4);
        params.bottomMargin = dp(8);
        handle.setLayoutParams(params);
        return handle;
    }

    private View buildHeader() {
        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("compose.location_title", "add location"));
        title.setTextSize(17 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, true));
        title.setTextColor(theme.primary);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(dp(16), dp(4), dp(16), dp(10));
        return title;
    }

    private View buildSearchRow() {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(16), dp(2), dp(16), dp(8));

        searchBox = new LinearLayout(activity);
        searchBox.setOrientation(LinearLayout.HORIZONTAL);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        HarpyInputs.applyBorder(activity, searchBox, theme, 12, false);

        ImageView searchIcon = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH, dp(18), theme.subtext);
        HarpyA11y.decorative(searchIcon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        iconLp.leftMargin = dp(12);
        searchBox.addView(searchIcon, iconLp);

        searchInput = new EditText(activity);
        searchInput.setBackground(null);
        searchInput.setHint(HarpyI18n.t("compose.location_search_hint", "search locations"));
        searchInput.setTextColor(theme.text);
        searchInput.setHintTextColor(theme.subtext);
        searchInput.setHighlightColor(HarpyTheme.withAlpha(theme.primary, 0x44));
        searchInput.setTextSize(15 + theme.fontDelta);
        searchInput.setTypeface(Fonts.openSans(activity, false));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setPadding(dp(10), dp(10), dp(4), dp(10));
        searchInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (searchBox != null) {
                    HarpyInputs.applyBorder(activity, searchBox, theme, 12, hasFocus);
                }
            }
        });
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    mainHandler.removeCallbacks(pendingSearch);
                    String q = searchInput.getText() != null
                            ? searchInput.getText().toString().trim() : "";
                    hideKeyboard();
                    runSearch(q);
                    return true;
                }
                return false;
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (clearButton != null) {
                    clearButton.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                mainHandler.removeCallbacks(pendingSearch);
                mainHandler.postDelayed(pendingSearch, SEARCH_DEBOUNCE_MS);
            }
        });
        searchBox.addView(searchInput, new LinearLayout.LayoutParams(0, -2, 1f));

        clearButton = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(16), theme.subtext);
        int clearSize = dp(36);
        int clearPad = dp(10);
        clearButton.setPadding(clearPad, clearPad, clearPad, clearPad);
        clearButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        clearButton.setVisibility(View.GONE);
        HarpyA11y.button(clearButton, HarpyI18n.t("common.clear", "clear"));
        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainHandler.removeCallbacks(pendingSearch);
                searchInput.setText("");
            }
        });
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(clearSize, clearSize);
        clearLp.rightMargin = dp(4);
        searchBox.addView(clearButton, clearLp);

        wrap.addView(searchBox, new LinearLayout.LayoutParams(-1, -2));
        return wrap;
    }

    private View buildRemoveRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 0));
        row.setClickable(true);
        row.setFocusable(true);

        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.DELETE, dp(18), theme.error);
        HarpyA11y.decorative(icon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        iconLp.rightMargin = dp(14);
        row.addView(icon, iconLp);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        String removeLabel = HarpyI18n.t("compose.location_remove", "remove location");
        TextView title = new TextView(activity);
        title.setText(removeLabel);
        title.setTextSize(15 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.error);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);

        String currentLabel = displayPlaceName(currentPlace);
        if (!currentLabel.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(currentLabel);
            sub.setTextSize(12 + theme.fontDelta);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
            slp.topMargin = dp(2);
            texts.addView(sub, slp);
        }

        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        HarpyA11y.button(row, removeLabel);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                if (listener != null) listener.onPlaceSelected(null);
            }
        });
        return row;
    }

    private View buildResultsArea() {
        FrameLayout frame = new FrameLayout(activity);
        int listHeight = activity.getResources().getDisplayMetrics().heightPixels * 2 / 5;
        frame.setLayoutParams(new LinearLayout.LayoutParams(-1, listHeight));

        placeList = new ListView(activity);
        placeList.setDivider(null);
        placeList.setDividerHeight(0);
        placeList.setSelector(new ColorDrawable(Color.TRANSPARENT));
        adapter = new PlaceAdapter();
        placeList.setAdapter(adapter);
        placeList.setVisibility(View.GONE);
        frame.addView(placeList, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setGravity(Gravity.CENTER);
        HarpySpinner spinner = new HarpySpinner(activity, theme);
        loadingBox.addView(spinner, new LinearLayout.LayoutParams(dp(28), dp(28)));
        loadingBox.setVisibility(View.GONE);
        frame.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyView = new TextView(activity);
        emptyView.setText(HarpyI18n.t("compose.location_prompt", "type to search for a location"));
        emptyView.setTextSize(14 + theme.fontDelta);
        emptyView.setTypeface(Fonts.comfortaaLight(activity));
        emptyView.setTextColor(theme.subtext);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(dp(24), dp(20), dp(24), dp(20));
        frame.addView(emptyView, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme,
                HarpyI18n.t("compose.location_failed", "could not search locations"),
                new Runnable() {
                    @Override
                    public void run() {
                        runSearch(lastQuery);
                    }
                });
        errorView.setVisibility(View.GONE);
        frame.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        return frame;
    }

    private void showState(int state) {
        // 0 = loading, 1 = list, 2 = empty/prompt, 3 = error
        if (loadingBox != null) loadingBox.setVisibility(state == 0 ? View.VISIBLE : View.GONE);
        if (placeList != null) placeList.setVisibility(state == 1 ? View.VISIBLE : View.GONE);
        if (emptyView != null) emptyView.setVisibility(state == 2 ? View.VISIBLE : View.GONE);
        if (errorView != null) errorView.setVisibility(state == 3 ? View.VISIBLE : View.GONE);
    }

    private void runSearch(final String query) {
        if (dismissed) return;
        lastQuery = query != null ? query : "";
        final int gen = ++requestGen;

        if (lastQuery.isEmpty()) {
            places.clear();
            if (adapter != null) adapter.notifyDataSetChanged();
            if (emptyView != null) {
                emptyView.setText(HarpyI18n.t(
                        "compose.location_prompt", "type to search for a location"));
            }
            showState(2);
            return;
        }

        HarpyBackend.Provider provider = HarpyBackend.get();
        BackendServices.ComposeService compose = provider != null ? provider.compose() : null;
        if (compose == null) {
            showError(HarpyI18n.t("compose.location_unavailable", "location service unavailable"));
            return;
        }

        showState(0);
        compose.searchPlaces(lastQuery, new BackendTypes.Callback<List<BackendTypes.PlaceItem>>() {
            @Override
            public void onSuccess(final List<BackendTypes.PlaceItem> result) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (dismissed || gen != requestGen
                                || activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        places.clear();
                        if (result != null) {
                            for (BackendTypes.PlaceItem item : result) {
                                if (item != null && !displayPlaceName(item).isEmpty()) {
                                    places.add(item);
                                }
                            }
                        }
                        if (adapter != null) adapter.notifyDataSetChanged();
                        if (places.isEmpty()) {
                            if (emptyView != null) {
                                emptyView.setText(HarpyI18n.t(
                                        "compose.location_empty", "no locations found"));
                            }
                            showState(2);
                        } else {
                            showState(1);
                        }
                    }
                });
            }

            @Override
            public void onError(final BackendTypes.Error error) {
                Log.w(TAG, "Place search failed: " + error);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (dismissed || gen != requestGen
                                || activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        String msg = (error != null && !error.message.isEmpty())
                                ? error.message
                                : HarpyI18n.t("compose.location_failed",
                                        "could not search locations");
                        showError(msg, ErrorRetryView.formatError("LocationSearch", error));
                    }
                });
            }
        });
    }

    private void showError(String message) {
        showError(message, "");
    }

    private void showError(String message, String detail) {
        if (errorView != null) {
            errorView.setMessage(message);
            errorView.setDetail(detail);
        }
        showState(3);
    }

    private static String displayPlaceName(BackendTypes.PlaceItem place) {
        if (place == null) return "";
        if (place.name != null && !place.name.isEmpty()) return place.name;
        if (place.fullName != null && !place.fullName.isEmpty()) return place.fullName;
        return "";
    }

    private static String displayPlaceSubtitle(BackendTypes.PlaceItem place) {
        if (place == null) return "";
        String primary = displayPlaceName(place);
        if (place.fullName != null && !place.fullName.isEmpty()
                && !place.fullName.equals(primary)) {
            return place.fullName;
        }
        if (place.country != null && !place.country.isEmpty()
                && !place.country.equals(primary)) {
            return place.country;
        }
        return "";
    }

    private static boolean matchesPlace(BackendTypes.PlaceItem a, BackendTypes.PlaceItem b) {
        if (a == null || b == null) return false;
        if (!TextUtils.isEmpty(a.id) && !TextUtils.isEmpty(b.id)) {
            return a.id.equals(b.id);
        }
        return displayPlaceName(a).equalsIgnoreCase(displayPlaceName(b));
    }

    private void hideKeyboard() {
        if (searchInput == null) return;
        searchInput.clearFocus();
        try {
            InputMethodManager imm = (InputMethodManager)
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private int resolveNavBarHeight() {
        int id = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        return id > 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }

    private void dismiss() {
        if (dismissed) return;
        dismissed = true;
        requestGen++;
        mainHandler.removeCallbacks(pendingSearch);
        hideKeyboard();
        scrim.animate().cancel();
        panel.animate().cancel();
        if (theme.performanceMode || activity.isFinishing() || activity.isDestroyed()) {
            if (overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
            return;
        }
        float target = panel.getHeight();
        if (target <= 0f) target = panel.getTranslationY();
        if (target <= 0f) {
            target = activity.getResources().getDisplayMetrics().heightPixels;
        }
        panel.animate().translationY(target).setDuration(150L)
                .setInterpolator(new DecelerateInterpolator()).start();
        scrim.animate().alpha(0f).setDuration(150L).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        }).start();
        scrim.setClickable(false);
        panel.setClickable(false);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private final class PlaceAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return places.size();
        }

        @Override
        public Object getItem(int position) {
            return places.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            RowHolder holder;
            if (convertView instanceof LinearLayout && convertView.getTag() instanceof RowHolder) {
                row = (LinearLayout) convertView;
                holder = (RowHolder) convertView.getTag();
            } else {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dp(52));
                row.setPadding(dp(16), dp(10), dp(16), dp(10));
                row.setBackground(HarpyButtons.transparentRipple(activity, theme, 0));

                ImageView pin = HarpyIcons.create(
                        activity, HarpyIcons.Icon.MAP_PIN, dp(20), theme.subtext);
                HarpyA11y.decorative(pin);
                LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(dp(20), dp(20));
                pinLp.rightMargin = dp(14);
                row.addView(pin, pinLp);

                LinearLayout texts = new LinearLayout(activity);
                texts.setOrientation(LinearLayout.VERTICAL);

                TextView nameView = new TextView(activity);
                nameView.setTextSize(15 + theme.fontDelta);
                nameView.setTypeface(Fonts.comfortaa(activity, false));
                nameView.setSingleLine(true);
                nameView.setEllipsize(TextUtils.TruncateAt.END);
                texts.addView(nameView);

                TextView subView = new TextView(activity);
                subView.setTextSize(12 + theme.fontDelta);
                subView.setTypeface(Fonts.openSans(activity, false));
                subView.setTextColor(theme.subtext);
                subView.setSingleLine(true);
                subView.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
                subLp.topMargin = dp(2);
                texts.addView(subView, subLp);

                row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

                ImageView check = HarpyIcons.create(
                        activity, HarpyIcons.Icon.CHECK, dp(18), theme.primary);
                HarpyA11y.decorative(check);
                LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(dp(18), dp(18));
                checkLp.leftMargin = dp(10);
                row.addView(check, checkLp);

                holder = new RowHolder();
                holder.pin = pin;
                holder.name = nameView;
                holder.subtitle = subView;
                holder.check = check;
                row.setTag(holder);
            }

            final BackendTypes.PlaceItem item = places.get(position);
            boolean selected = matchesPlace(currentPlace, item);
            String name = displayPlaceName(item);
            String subtitle = displayPlaceSubtitle(item);

            HarpyIcons.setColor(holder.pin, selected ? theme.primary : theme.subtext);
            holder.name.setText(name);
            holder.name.setTextColor(selected ? theme.primary : theme.text);
            holder.name.setTypeface(Fonts.comfortaa(activity, selected));
            if (subtitle.isEmpty()) {
                holder.subtitle.setVisibility(View.GONE);
            } else {
                holder.subtitle.setVisibility(View.VISIBLE);
                holder.subtitle.setText(subtitle);
            }
            holder.check.setVisibility(selected ? View.VISIBLE : View.GONE);

            String a11yLabel = subtitle.isEmpty() ? name : (name + ", " + subtitle);
            HarpyA11y.button(row, a11yLabel);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                    if (listener != null) listener.onPlaceSelected(item);
                }
            });
            return row;
        }
    }

    private static final class RowHolder {
        ImageView pin;
        TextView name;
        TextView subtitle;
        ImageView check;
    }
}
