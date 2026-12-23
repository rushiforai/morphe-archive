package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

/**
 * Centered searchable modal dialog for picking the trends WOEID location
 * (matches Harpy TrendsLocationSelectionDialog, slice t02-18 / t02-22).
 */
final class TrendsLocationSheet {

    interface Listener {
        void onLocationSelected(int woeid, String name);

        void onOpenExploreInX();
    }

    static final int WOEID_WORLDWIDE = 1;
    private static final String OVERLAY_TAG = "f4t_trends_location_sheet";
    private static final int SCRIM_COLOR = 0x8A000000;

    private static final int[] LOCATION_WOEIDS = {
            WOEID_WORLDWIDE, 23424977, 23424975, 23424856, 23424775,
            23424748, 23424829, 23424819, 23424950, 23424853,
            23424768, 23424900, 23424868, 23424848, 23424846,
            23424922, 23424934, 23424948, 23424960, 23424984,
            23424909, 23424923, 23424969, 23424747, 23424787,
    };

    private static final String[] LOCATION_NAMES = {
            "worldwide", "United States", "United Kingdom", "Japan", "Canada",
            "Australia", "Germany", "France", "Spain", "Italy",
            "Brazil", "Mexico", "South Korea", "India", "Indonesia",
            "Pakistan", "Philippines", "Singapore", "Thailand", "Vietnam",
            "Netherlands", "Poland", "Turkey", "Argentina", "Colombia",
    };

    private final Activity activity;
    private final HarpyTheme theme;
    private final int selectedWoeid;
    private final Listener listener;
    private final FrameLayout overlay;
    private final View scrim;
    private final LinearLayout panel;
    private android.widget.ListView locationList;
    private TextView emptyNotice;
    private LocationAdapter locationAdapter;
    private final java.util.List<Integer> filteredIndices = new java.util.ArrayList<>();
    private EditText filterInput;
    private FrameLayout filterWrap;
    private GradientDrawable unfocusedBg;
    private GradientDrawable focusedBg;
    private String query = "";
    private boolean dismissed;

    private TrendsLocationSheet(Activity activity, HarpyTheme theme,
                                int selectedWoeid, Listener listener) {
        this.activity = activity;
        this.theme = theme;
        this.selectedWoeid = selectedWoeid;
        this.listener = listener;

        overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, android.view.KeyEvent event) {
                if (keyCode == android.view.KeyEvent.KEYCODE_BACK
                        && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                    dismiss();
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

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
        panel.setPadding(dp(20), dp(20), dp(20), dp(12));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        panelBg.setCornerRadius(dp(12));
        panel.setBackground(panelBg);

        panel.addView(buildHeader());
        panel.addView(buildFilterField(), topMarginParams(14));
        panel.addView(buildFindLocationRow(), topMarginParams(8));

        FrameLayout listWrap = new FrameLayout(activity);
        locationList = new android.widget.ListView(activity);
        locationList.setDivider(null);
        locationList.setDividerHeight(0);
        locationList.setSelector(new android.graphics.drawable.ColorDrawable(0x00000000));
        locationAdapter = new LocationAdapter();
        locationList.setAdapter(locationAdapter);
        listWrap.addView(locationList, new FrameLayout.LayoutParams(-1, -1));

        emptyNotice = new TextView(activity);
        emptyNotice.setText(HarpyI18n.t("trends.no_locations", "no locations found"));
        emptyNotice.setTextSize(14 + theme.fontDelta);
        emptyNotice.setTypeface(Fonts.comfortaaLight(activity));
        emptyNotice.setTextColor(theme.subtext);
        emptyNotice.setGravity(Gravity.CENTER);
        emptyNotice.setPadding(dp(12), dp(20), dp(12), dp(20));
        emptyNotice.setVisibility(View.GONE);
        listWrap.addView(emptyNotice, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL));

        int maxH = activity.getResources().getDisplayMetrics().heightPixels * 2 / 5;
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, maxH);
        scrollLp.topMargin = dp(10);
        panel.addView(listWrap, scrollLp);
        renderLocations();

        panel.addView(buildOpenExploreRow(), topMarginParams(8));

        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        int margin = dp(32);
        panelParams.setMargins(margin, margin, margin, margin);
        overlay.addView(panel, panelParams);
    }

    static void show(Activity activity, HarpyTheme theme, int selectedWoeid, Listener listener) {
        if (activity == null || theme == null || listener == null) return;
        if (activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;
        TrendsLocationSheet sheet = new TrendsLocationSheet(
                activity, theme, selectedWoeid, listener);
        sheet.attach(decor);
    }

    private void attach(ViewGroup decor) {
        decor.addView(overlay);
        overlay.requestFocus();
        scrim.setAlpha(0f);
        panel.setAlpha(0f);
        panel.setScaleX(0.95f);
        panel.setScaleY(0.95f);
        panel.post(new Runnable() {
            @Override
            public void run() {
                if (dismissed) return;
                panel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180).start();
                scrim.animate().alpha(1f).setDuration(180).start();
            }
        });
        try {
            overlay.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
        }
    }

    private View buildHeader() {
        TextView header = new TextView(activity);
        header.setText(HarpyI18n.t("trends.location_title", "change the trends location"));
        header.setTextSize(20 + theme.fontDelta);
        header.setTypeface(Fonts.comfortaaLight(activity));
        header.setTextColor(theme.text);
        header.setGravity(Gravity.CENTER);
        return header;
    }

    private View buildFilterField() {
        filterWrap = new FrameLayout(activity);
        unfocusedBg = fieldBg(1, theme.divider);
        focusedBg = fieldBg(2, theme.primary);
        filterWrap.setBackground(unfocusedBg);

        filterInput = new EditText(activity);
        filterInput.setBackground(null);
        filterInput.setHint(selectedName());
        filterInput.setHintTextColor(theme.subtext);
        filterInput.setTextColor(theme.text);
        filterInput.setTextSize(15 + theme.fontDelta);
        filterInput.setTypeface(Fonts.comfortaaLight(activity));
        filterInput.setSingleLine(true);
        filterInput.setInputType(InputType.TYPE_CLASS_TEXT);
        filterInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        filterInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (filterWrap != null) {
                    filterWrap.setBackground(hasFocus ? focusedBg : unfocusedBg);
                }
            }
        });
        filterInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                renderLocations();
            }
        });
        filterWrap.addView(filterInput, new FrameLayout.LayoutParams(-1, -2));
        return filterWrap;
    }

    private String selectedName() {
        for (int i = 0; i < LOCATION_WOEIDS.length; i++) {
            if (LOCATION_WOEIDS[i] == selectedWoeid) {
                return LOCATION_WOEIDS[i] == WOEID_WORLDWIDE
                        ? HarpyI18n.t("trends.worldwide", "worldwide")
                        : LOCATION_NAMES[i];
            }
        }
        return HarpyI18n.t("trends.worldwide", "worldwide");
    }

    private void renderLocations() {
        filteredIndices.clear();
        for (int i = 0; i < LOCATION_WOEIDS.length; i++) {
            int woeid = LOCATION_WOEIDS[i];
            String display = woeid == WOEID_WORLDWIDE
                    ? HarpyI18n.t("trends.worldwide", "worldwide")
                    : LOCATION_NAMES[i];
            if (!query.isEmpty() && !display.toLowerCase(Locale.ROOT).contains(query)
                    && !LOCATION_NAMES[i].toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            filteredIndices.add(i);
        }
        if (locationList != null) {
            locationList.setVisibility(filteredIndices.isEmpty() ? View.GONE : View.VISIBLE);
        }
        if (emptyNotice != null) {
            emptyNotice.setVisibility(filteredIndices.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (locationAdapter != null) {
            locationAdapter.notifyDataSetChanged();
        }
    }

    private final class LocationAdapter extends android.widget.BaseAdapter {
        @Override
        public int getCount() {
            return filteredIndices.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredIndices.get(position);
        }

        @Override
        public long getItemId(int position) {
            return LOCATION_WOEIDS[filteredIndices.get(position)];
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            int idx = filteredIndices.get(position);
            final int woeid = LOCATION_WOEIDS[idx];
            final String labelText = woeid == WOEID_WORLDWIDE
                    ? HarpyI18n.t("trends.worldwide", "worldwide")
                    : LOCATION_NAMES[idx];
            boolean selected = woeid == selectedWoeid;

            LinearLayout row;
            RadioDotView radio;
            TextView label;
            if (convertView instanceof LinearLayout && convertView.getTag() instanceof RowHolder) {
                row = (LinearLayout) convertView;
                RowHolder holder = (RowHolder) convertView.getTag();
                radio = holder.radio;
                label = holder.label;
            } else {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(6), dp(10), dp(6), dp(10));

                radio = new RadioDotView(activity, selected, theme);
                row.addView(radio, new LinearLayout.LayoutParams(dp(20), dp(20)));

                label = new TextView(activity);
                label.setTextSize(15 + theme.fontDelta);
                label.setTypeface(Fonts.comfortaaLight(activity));
                label.setTextColor(theme.text);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                lp.leftMargin = dp(16);
                row.addView(label, lp);

                RowHolder holder = new RowHolder();
                holder.radio = radio;
                holder.label = label;
                row.setTag(holder);
            }
            radio.setSelectedState(selected);
            label.setText(labelText);
            HarpyA11y.tab(row, labelText, selected);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                    if (woeid != selectedWoeid) {
                        listener.onLocationSelected(woeid, labelText);
                    }
                }
            });
            return row;
        }
    }

    private static final class RowHolder {
        RadioDotView radio;
        TextView label;
    }

    private View buildFindLocationRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(12), dp(8));
        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.MAP_PIN,
                dp(18), theme.primary);
        row.addView(icon, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView text = new TextView(activity);
        text.setText(HarpyI18n.t("trends.find_location", "find trends location"));
        text.setTextSize(14 + theme.fontDelta);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.primary);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(10);
        row.addView(text, lp);
        HarpyA11y.button(row, text.getText());
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFindLocationDialog();
            }
        });
        return row;
    }

    private void showFindLocationDialog() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        final String[] options = {
                HarpyI18n.t("trends.find_nearby", "use my location"),
                HarpyI18n.t("trends.find_custom", "enter coordinates"),
        };
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_trends_find_dialog")
                .title(HarpyI18n.t("trends.find_location", "find trends location"))
                .items(options, new HarpyDialog.OnItemClickListener() {
                    @Override
                    public void onItemClick(HarpyDialog dialog, int which) {
                        if (which == 0) {
                            locateNearby();
                        } else {
                            showCustomCoordinatesDialog();
                        }
                    }
                })
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
    }

    private void showCustomCoordinatesDialog() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        final EditText latInput = new EditText(activity);
        latInput.setHint(HarpyI18n.t("trends.latitude", "latitude"));
        latInput.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        latInput.setTextSize(15);
        latInput.setTypeface(Fonts.openSans(activity, false));
        HarpyInputs.styleField(activity, latInput, theme, 12, true);
        box.addView(latInput, new LinearLayout.LayoutParams(-1, -2));
        final EditText lonInput = new EditText(activity);
        lonInput.setHint(HarpyI18n.t("trends.longitude", "longitude"));
        lonInput.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        lonInput.setTextSize(15);
        lonInput.setTypeface(Fonts.openSans(activity, false));
        HarpyInputs.styleField(activity, lonInput, theme, 12, true);
        LinearLayout.LayoutParams lonLp = new LinearLayout.LayoutParams(-1, -2);
        lonLp.topMargin = dp(12);
        box.addView(lonInput, lonLp);
        final HarpyDialog[] holder = new HarpyDialog[1];
        holder[0] = new HarpyDialog.Builder(activity, theme)
                .tag("f4t_trends_coords_dialog")
                .title(HarpyI18n.t("trends.find_custom", "enter coordinates"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("trends.find_action", "find"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                double lat;
                                double lon;
                                try {
                                    lat = Double.parseDouble(latInput.getText().toString().trim());
                                    lon = Double.parseDouble(lonInput.getText().toString().trim());
                                } catch (Throwable t) {
                                    toast(HarpyI18n.t("trends.invalid_coords",
                                            "invalid coordinates"));
                                    return;
                                }
                                if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
                                    toast(HarpyI18n.t("trends.invalid_coords",
                                            "invalid coordinates"));
                                    return;
                                }
                                if (holder[0] != null) holder[0].dismiss();
                                resolveAndSelect(lat, lon);
                            }
                        })
                .autoDismissPositive(false)
                .show();
    }

    private void locateNearby() {
        if (activity.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                != android.content.pm.PackageManager.PERMISSION_GRANTED
                && activity.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            toast(HarpyI18n.t("trends.location_permission",
                    "location permission not granted"));
            return;
        }
        android.location.Location best = null;
        try {
            android.location.LocationManager lm = (android.location.LocationManager)
                    activity.getSystemService(Context.LOCATION_SERVICE);
            if (lm != null) {
                String[] providers = {
                        android.location.LocationManager.GPS_PROVIDER,
                        android.location.LocationManager.NETWORK_PROVIDER,
                        android.location.LocationManager.PASSIVE_PROVIDER,
                };
                for (String provider : providers) {
                    android.location.Location loc = null;
                    try {
                        loc = lm.getLastKnownLocation(provider);
                    } catch (Throwable ignored) {
                    }
                    if (loc != null && (best == null
                            || loc.getTime() > best.getTime())) {
                        best = loc;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (best == null) {
            toast(HarpyI18n.t("trends.location_unavailable",
                    "location unavailable"));
            return;
        }
        resolveAndSelect(best.getLatitude(), best.getLongitude());
    }

    private void resolveAndSelect(final double lat, final double lon) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String country = "";
                String admin = "";
                String locality = "";
                try {
                    android.location.Geocoder geocoder =
                            new android.location.Geocoder(activity, Locale.getDefault());
                    java.util.List<android.location.Address> results =
                            geocoder.getFromLocation(lat, lon, 1);
                    if (results != null && !results.isEmpty()) {
                        android.location.Address address = results.get(0);
                        if (address != null) {
                            country = address.getCountryName() != null
                                    ? address.getCountryName() : "";
                            admin = address.getAdminArea() != null
                                    ? address.getAdminArea() : "";
                            locality = address.getLocality() != null
                                    ? address.getLocality() : "";
                        }
                    }
                } catch (Throwable ignored) {
                }
                final int matched = matchLocation(country, admin, locality);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (dismissed || activity.isFinishing() || activity.isDestroyed()) return;
                        if (matched < 0) {
                            toast(HarpyI18n.t("trends.location_not_supported",
                                    "location is not in the supported list"));
                            return;
                        }
                        int woeid = LOCATION_WOEIDS[matched];
                        String label = HarpyI18n.t("trends.worldwide", "worldwide");
                        if (woeid != WOEID_WORLDWIDE) {
                            label = LOCATION_NAMES[matched];
                        }
                        dismiss();
                        listener.onLocationSelected(woeid, label);
                    }
                });
            }
        }).start();
    }

    private static int matchLocation(String country, String admin, String locality) {
        String[] candidates = {country, admin, locality};
        for (int i = 1; i < LOCATION_WOEIDS.length; i++) {
            String name = LOCATION_NAMES[i];
            for (String candidate : candidates) {
                if (candidate == null || candidate.trim().isEmpty()) continue;
                String c = candidate.trim();
                if (c.equalsIgnoreCase(name)
                        || c.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT))) {
                    return i;
                }
            }
        }
        return -1;
    }

    private void toast(String message) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        HarpyToast.show(activity, theme, message, false);
    }

    private View buildOpenExploreRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setPadding(dp(12), dp(10), dp(12), dp(8));

        ImageView iconView = HarpyIcons.create(
                activity, HarpyIcons.Icon.OPEN_EXTERNAL, dp(16), theme.primary);
        row.addView(iconView, new LinearLayout.LayoutParams(dp(16), dp(16)));

        TextView text = new TextView(activity);
        text.setText(HarpyI18n.t("trends.open_explore_x", "open explore in X"));
        text.setTextSize(14 + theme.fontDelta);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.primary);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(8);
        row.addView(text, lp);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                listener.onOpenExploreInX();
            }
        });
        return row;
    }

    private GradientDrawable fieldBg(int strokeDp, int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(strokeDp)), color);
        return bg;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private void dismiss() {
        if (dismissed) return;
        dismissed = true;
        if (filterInput != null) {
            filterInput.clearFocus();
            try {
                android.view.inputmethod.InputMethodManager imm =
                        (android.view.inputmethod.InputMethodManager) activity
                                .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(filterInput.getWindowToken(), 0);
            } catch (Throwable ignored) {
            }
        }
        scrim.animate().cancel();
        panel.animate().cancel();
        if (activity.isFinishing() || activity.isDestroyed()) {
            if (overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
            return;
        }
        panel.animate().alpha(0f).scaleX(0.95f).scaleY(0.95f).setDuration(150).start();
        scrim.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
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

    private static final class RadioDotView extends View {
        private boolean selected;
        private final HarpyTheme theme;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        RadioDotView(Context context, boolean selected, HarpyTheme theme) {
            super(context);
            this.selected = selected;
            this.theme = theme;
        }

        void setSelectedState(boolean next) {
            if (this.selected != next) {
                this.selected = next;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float stroke = Math.max(2f, getWidth() * 0.1f);
            float outerR = Math.min(cx, cy) - stroke;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setColor(selected ? theme.primary : theme.subtext);
            canvas.drawCircle(cx, cy, outerR, paint);
            if (selected) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, outerR * 0.52f, paint);
            }
        }
    }
}
