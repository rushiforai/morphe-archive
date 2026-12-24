package fr.josselinonduty.snapchat.travel;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.ui.BC;

/**
 * Schedules card: save a Teleport target or a start -> end Route with a speed, then let it start at
 * a chosen local time (daily or once). Entries live in Prefs JSON and are armed with AlarmManager
 * through TravelScheduleReceiver; "Run now" executes a saved movement immediately.
 */
public final class SchedulesDialog extends Dialog {
    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());

    private LinearLayout listBox;
    private LinearLayout teleportBox;
    private LinearLayout routeBox;
    private EditText nameField;
    private TextView typeTeleport;
    private TextView typeRoute;
    private EditText destField;
    private EditText startField;
    private EditText endField;
    private TextView speedValue;
    private SeekBar speedBar;
    private TextView loopChip;
    private TextView timeButton;
    private TextView repeatChip;

    private String type = TravelSchedules.TYPE_TELEPORT;
    private LocationSpoofer.LatLng destPoint;
    private String destLabel = "";
    private LocationSpoofer.LatLng startPoint;
    private String startLabel = "";
    private LocationSpoofer.LatLng endPoint;
    private String endLabel = "";
    private boolean loop = false;
    private boolean repeatDaily = true;
    private int hour;
    private int minute;

    public SchedulesDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        setCanceledOnTouchOutside(false);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MINUTE, 10);
        hour = cal.get(Calendar.HOUR_OF_DAY);
        minute = cal.get(Calendar.MINUTE);
        buildUi();
        refreshList();
        refreshTypeUi();
        updateTimeUi();
    }

    private void buildUi() {
        Context c = getContext();
        FrameLayout root = new FrameLayout(c);
        root.setBackgroundColor(Color.TRANSPARENT);
        View dim = new View(c);
        dim.setBackgroundColor(0x99000000);
        root.addView(dim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout column = BC.vertical(c);
        android.graphics.drawable.GradientDrawable sheetBg = new android.graphics.drawable.GradientDrawable();
        float rad = BC.dpf(c, 28f);
        sheetBg.setColor(0xFF160A14);
        sheetBg.setCornerRadii(new float[]{rad, rad, rad, rad, 0, 0, 0, 0});
        sheetBg.setStroke(Math.max(1, BC.dp(c, 1f)), 0x26FFFFFF);
        column.setBackground(sheetBg);
        column.setElevation(BC.dpf(c, 16f));
        column.setClickable(true);
        column.setPadding(BC.dp(c, 16f), BC.dp(c, 8f), BC.dp(c, 16f), BC.navBar(c) + BC.dp(c, 12f));

        View handle = new View(c);
        android.graphics.drawable.GradientDrawable hb = new android.graphics.drawable.GradientDrawable();
        hb.setCornerRadius(BC.dpf(c, 2f));
        hb.setColor(0x55FFFFFF);
        handle.setBackground(hb);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(BC.dp(c, 38f), BC.dp(c, 4f));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.bottomMargin = BC.dp(c, 10f);
        column.addView(handle, hlp);

        LinearLayout header = BC.horizontal(c);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titles = BC.vertical(c);
        titles.addView(BC.text(c, "Schedules", 22f, TravelStyle.TEXT, true), BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView sub = BC.text(c, "Save a movement and let it start at the time you choose.", 11.5f, TravelStyle.SUB, false);
        sub.setPadding(0, BC.dp(c, 2f), 0, 0);
        titles.addView(sub, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        header.addView(titles, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = BC.text(c, "\u00D7", 24f, TravelStyle.TEXT, true);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription(Loc.t("Close schedules"));
        close.setBackground(BC.pressable(BC.round(TravelStyle.CARD, BC.dpf(c, 19f), TravelStyle.STROKE, BC.dpf(c, 1f)),
                BC.alpha(TravelStyle.ACCENT, 0.22f)));
        close.setClickable(true);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, BC.lp(BC.dp(c, 38f), BC.dp(c, 38f)));
        column.addView(header, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 6f)));

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = BC.vertical(c);
        content.setPadding(0, BC.dp(c, 6f), 0, BC.dp(c, 10f));
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        listBox = BC.vertical(c);
        content.addView(listBox, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content.addView(sectionLabel(c, "NEW SCHEDULE"));
        nameField = field(c, "Name (optional)");
        content.addView(nameField, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 42f)), 0, 0, 0, BC.dp(c, 8f)));

        LinearLayout typeRow = BC.horizontal(c);
        typeTeleport = chip(c, "Teleport");
        typeTeleport.setOnClickListener(v -> {
            type = TravelSchedules.TYPE_TELEPORT;
            refreshTypeUi();
        });
        typeRoute = chip(c, "Route");
        typeRoute.setOnClickListener(v -> {
            type = TravelSchedules.TYPE_ROUTE;
            refreshTypeUi();
        });
        typeRow.addView(typeTeleport, BC.margins(BC.lp(0, BC.dp(c, 38f), 1f), 0, 0, BC.dp(c, 6f), 0));
        typeRow.addView(typeRoute, BC.lp(0, BC.dp(c, 38f), 1f));
        content.addView(typeRow, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        // Teleport fields.
        teleportBox = BC.vertical(c);
        LinearLayout destRow = BC.horizontal(c);
        destRow.setGravity(Gravity.CENTER_VERTICAL);
        destField = field(c, "Destination: address or lat, lon");
        destField.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        destField.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                geocode(destField, 0);
                return true;
            }
            return false;
        });
        destField.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) type = TravelSchedules.TYPE_TELEPORT;
        });
        TextView destFind = smallButton(c, "Find", true);
        destFind.setOnClickListener(v -> geocode(destField, 0));
        destRow.addView(destField, BC.margins(BC.lp(0, BC.dp(c, 42f), 1f), 0, 0, BC.dp(c, 6f), 0));
        destRow.addView(destFind, BC.lp(BC.dp(c, 62f), BC.dp(c, 42f)));
        teleportBox.addView(destRow);
        if (!TravelFavorites.list().isEmpty()) {
            HorizontalScrollView hs = new HorizontalScrollView(c);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout favRow = BC.horizontal(c);
            for (final TravelFavorites.Place place : TravelFavorites.list()) {
                TextView fav = smallButton(c, place.name, false);
                fav.setOnClickListener(v -> {
                    destPoint = new LocationSpoofer.LatLng(place.lat, place.lon);
                    destLabel = place.name;
                    setText(destField, place.name);
                });
                favRow.addView(fav, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 32f)), 0, BC.dp(c, 6f), BC.dp(c, 6f), 0));
            }
            hs.addView(favRow, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            teleportBox.addView(hs, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 38f)), 0, 0, 0, 0));
        }
        content.addView(teleportBox, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Route fields.
        routeBox = BC.vertical(c);
        routeBox.addView(sectionLabel(c, "ROUTE START"));
        LinearLayout startRow = BC.horizontal(c);
        startRow.setGravity(Gravity.CENTER_VERTICAL);
        startField = field(c, "Start address or lat, lon");
        startField.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        startField.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                geocode(startField, 1);
                return true;
            }
            return false;
        });
        TextView startFind = smallButton(c, "Find", true);
        startFind.setOnClickListener(v -> geocode(startField, 1));
        startRow.addView(startField, BC.margins(BC.lp(0, BC.dp(c, 42f), 1f), 0, 0, BC.dp(c, 6f), 0));
        startRow.addView(startFind, BC.lp(BC.dp(c, 62f), BC.dp(c, 42f)));
        routeBox.addView(startRow);
        TextView currentChip = smallButton(c, "Use current position as start", false);
        currentChip.setOnClickListener(v -> {
            startPoint = new LocationSpoofer.LatLng(LocationSpoofer.getLat(), LocationSpoofer.getLon());
            startLabel = "Current";
            setText(startField, "Current position");
        });
        routeBox.addView(currentChip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 32f)), 0, BC.dp(c, 6f), 0, BC.dp(c, 4f)));
        routeBox.addView(sectionLabel(c, "ROUTE END"));
        LinearLayout endRow = BC.horizontal(c);
        endRow.setGravity(Gravity.CENTER_VERTICAL);
        endField = field(c, "End address or lat, lon");
        endField.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        endField.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                geocode(endField, 2);
                return true;
            }
            return false;
        });
        TextView endFind = smallButton(c, "Find", true);
        endFind.setOnClickListener(v -> geocode(endField, 2));
        endRow.addView(endField, BC.margins(BC.lp(0, BC.dp(c, 42f), 1f), 0, 0, BC.dp(c, 6f), 0));
        endRow.addView(endFind, BC.lp(BC.dp(c, 62f), BC.dp(c, 42f)));
        routeBox.addView(endRow);
        if (!TravelFavorites.list().isEmpty()) {
            HorizontalScrollView hs = new HorizontalScrollView(c);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout favRow = BC.horizontal(c);
            for (final TravelFavorites.Place place : TravelFavorites.list()) {
                TextView fav = smallButton(c, place.name, false);
                fav.setOnClickListener(v -> {
                    endPoint = new LocationSpoofer.LatLng(place.lat, place.lon);
                    endLabel = place.name;
                    setText(endField, place.name);
                });
                favRow.addView(fav, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 32f)), 0, BC.dp(c, 6f), BC.dp(c, 6f), 0));
            }
            hs.addView(favRow, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            routeBox.addView(hs, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 38f)), 0, 0, 0, 0));
        }

        LinearLayout speedRow = BC.horizontal(c);
        speedRow.setGravity(Gravity.CENTER_VERTICAL);
        speedValue = BC.text(c, "Speed", 12f, TravelStyle.SUB, false);
        speedRow.addView(speedValue, BC.lp(BC.dp(c, 112f), ViewGroup.LayoutParams.WRAP_CONTENT));
        speedBar = new SeekBar(c);
        speedBar.setMax(115);
        int startSpeed = Math.round(LocationSpoofer.getSpeedKmh());
        speedBar.setProgress(Math.max(0, Math.min(115, startSpeed - 5)));
        speedBar.setProgressTintList(android.content.res.ColorStateList.valueOf(TravelStyle.ACCENT));
        speedBar.setThumbTintList(android.content.res.ColorStateList.valueOf(TravelStyle.ACCENT));
        speedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                speedValue.setText(Loc.t("Speed ") + (progress + 5) + Loc.t(" km/h"));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        speedRow.addView(speedBar, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        routeBox.addView(speedRow, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, BC.dp(c, 4f), 0, 0));
        loopChip = smallButton(c, "Loop off", false);
        loopChip.setOnClickListener(v -> {
            loop = !loop;
            updateLoopUi();
        });
        routeBox.addView(loopChip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 32f)), 0, BC.dp(c, 4f), 0, 0));
        content.addView(routeBox, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Time + repeat.
        content.addView(sectionLabel(c, "START TIME"));
        LinearLayout timeRow = BC.horizontal(c);
        timeButton = smallButton(c, "08:00", true);
        timeButton.setOnClickListener(v -> pickTime());
        timeRow.addView(timeButton, BC.margins(BC.lp(0, BC.dp(c, 42f), 1f), 0, 0, BC.dp(c, 8f), 0));
        repeatChip = smallButton(c, "Daily", false);
        repeatChip.setOnClickListener(v -> {
            repeatDaily = !repeatDaily;
            updateTimeUi();
        });
        timeRow.addView(repeatChip, BC.lp(0, BC.dp(c, 42f), 1f));
        content.addView(timeRow, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, BC.dp(c, 4f), 0, BC.dp(c, 6f)));

        TextView save = smallButton(c, "Save schedule", true);
        save.setOnClickListener(v -> saveSchedule());
        content.addView(save, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 46f)));

        TextView foot = BC.text(c, "Schedules fire through Android alarms; allow Alarms & reminders for minute accuracy. After a reboot they re-arm on boot.",
                10.5f, TravelStyle.FAINT, false);
        foot.setPadding(0, BC.dp(c, 8f), 0, 0);
        foot.setLineSpacing(BC.dpf(c, 2f), 1.04f);
        content.addView(foot);

        column.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = BC.statusBar(c) + BC.dp(c, 54f);
        root.addView(column, sheetLp);
        TravelStyle.sansify(root);
        setContentView(root);
    }

    private TextView sectionLabel(Context c, String text) {
        TextView tv = BC.text(c, text, 10.5f, TravelStyle.FAINT, true);
        tv.setLetterSpacing(0.10f);
        tv.setPadding(BC.dp(c, 2f), BC.dp(c, 10f), 0, BC.dp(c, 4f));
        return tv;
    }

    private EditText field(Context c, String hint) {
        EditText e = new EditText(c);
        e.setHint(Loc.t(hint));
        e.setHintTextColor(TravelStyle.FAINT);
        e.setTextColor(TravelStyle.TEXT);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setBackground(BC.round(TravelStyle.CARD, BC.dpf(c, 12f), TravelStyle.STROKE, BC.dpf(c, 1f)));
        e.setPadding(BC.dp(c, 12f), 0, BC.dp(c, 12f), 0);
        return e;
    }

    private TextView chip(Context c, String label) {
        TextView tv = BC.text(c, label, 13f, TravelStyle.TEXT, true);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setClickable(true);
        tv.setPadding(BC.dp(c, 10f), 0, BC.dp(c, 10f), 0);
        return tv;
    }

    private TextView smallButton(Context c, String label, boolean primary) {
        TextView tv = BC.text(c, label, 12.5f, TravelStyle.TEXT, true);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setPadding(BC.dp(c, 12f), 0, BC.dp(c, 12f), 0);
        tv.setBackground(primary
                ? BC.pressable(BC.round(TravelStyle.ACCENT, BC.dpf(c, 12f)), BC.alpha(0xFFFFFFFF, 0.18f))
                : BC.pressable(BC.round(TravelStyle.CARD, BC.dpf(c, 12f), TravelStyle.STROKE, BC.dpf(c, 1f)), BC.alpha(TravelStyle.ACCENT, 0.20f)));
        tv.setClickable(true);
        return tv;
    }

    private void styleChoice(TextView tv, boolean selected) {
        if (tv == null) return;
        Context c = getContext();
        tv.setTextColor(TravelStyle.TEXT);
        tv.setBackground(selected
                ? BC.round(TravelStyle.ACCENT, BC.dpf(c, 13f))
                : BC.round(TravelStyle.CARD, BC.dpf(c, 13f), TravelStyle.STROKE, BC.dpf(c, 1f)));
    }

    private void refreshTypeUi() {
        boolean teleport = TravelSchedules.TYPE_TELEPORT.equals(type);
        styleChoice(typeTeleport, teleport);
        styleChoice(typeRoute, !teleport);
        teleportBox.setVisibility(teleport ? View.VISIBLE : View.GONE);
        routeBox.setVisibility(teleport ? View.GONE : View.VISIBLE);
        updateLoopUi();
    }

    private void updateLoopUi() {
        if (loopChip == null) return;
        loopChip.setText(loop ? Loc.t("Loop on") : Loc.t("Loop off"));
        styleChoice(loopChip, loop);
    }

    private void updateTimeUi() {
        if (timeButton != null) timeButton.setText(TravelSchedules.timeLabel(hour, minute));
        if (repeatChip != null) {
            repeatChip.setText(repeatDaily ? Loc.t("Daily") : Loc.t("Once"));
            styleChoice(repeatChip, repeatDaily);
        }
    }

    private void pickTime() {
        try {
            TimePickerDialog d = new TimePickerDialog(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert,
                    (view, h, m) -> {
                        hour = h;
                        minute = m;
                        updateTimeUi();
                    }, hour, minute, true);
            d.show();
        } catch (Throwable ignored) {
        }
    }

    private void setText(EditText field, String text) {
        if (field == null) return;
        field.setText(text);
        try {
            field.setSelection(text.length());
        } catch (Throwable ignored) {
        }
    }

    private void geocode(final EditText field, final int which) {
        final String q = field.getText() == null ? "" : field.getText().toString().trim();
        if (q.isEmpty()) {
            Toast.makeText(getContext(), Loc.t("Type an address, place or lat, lon first"), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(field.getWindowToken(), 0);
        } catch (Throwable ignored) {
        }
        double[] coords = TravelGeo.parseCoordinates(q);
        if (coords != null) {
            TravelGeo.Place place = new TravelGeo.Place(String.format(Locale.US, "%.5f, %.5f", coords[0], coords[1]),
                    String.format(Locale.US, "%.5f, %.5f", coords[0], coords[1]), coords[0], coords[1]);
            applyPlace(field, which, place);
            return;
        }
        field.setHint(Loc.t("Searching…"));
        new Thread(() -> {
            final TravelGeo.Place found = TravelGeo.geocode(q);
            main.post(() -> {
                if (!isShowing()) return;
                field.setHint(which == 0 ? Loc.t("Destination: address or lat, lon") : (which == 1 ? "Start address or lat, lon" : "End address or lat, lon"));
                if (found == null) {
                    Toast.makeText(getContext(), Loc.t("No place found"), Toast.LENGTH_SHORT).show();
                    return;
                }
                applyPlace(field, which, found);
            });
        }, "SnapTweaksScheduleSearch").start();
    }

    private void applyPlace(EditText field, int which, TravelGeo.Place place) {
        LocationSpoofer.LatLng p = new LocationSpoofer.LatLng(place.lat, place.lon);
        if (which == 0) {
            destPoint = p;
            destLabel = place.name;
        } else if (which == 1) {
            startPoint = p;
            startLabel = place.name;
        } else {
            endPoint = p;
            endLabel = place.name;
        }
        setText(field, place.name);
    }

    private void refreshList() {
        if (listBox == null) return;
        Context c = getContext();
        listBox.removeAllViews();
        List<TravelSchedules.Schedule> items = TravelSchedules.list();
        if (items.isEmpty()) {
            TextView empty = BC.text(c, "No schedules yet. Save a Teleport or Route below and it will start at the time you pick.",
                    12f, TravelStyle.SUB, false);
            empty.setLineSpacing(BC.dpf(c, 2f), 1.05f);
            empty.setPadding(0, BC.dp(c, 6f), 0, BC.dp(c, 4f));
            listBox.addView(empty, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TravelStyle.sansify(listBox);
            return;
        }
        for (final TravelSchedules.Schedule s : items) {
            LinearLayout card = BC.vertical(c);
            card.setBackground(BC.round(TravelStyle.CARD, BC.dpf(c, 16f), s.enabled ? TravelStyle.ACCENT : TravelStyle.STROKE, BC.dpf(c, s.enabled ? 2f : 1f)));
            card.setPadding(BC.dp(c, 12f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
            TextView name = BC.text(c, s.name, 14.5f, TravelStyle.TEXT, true);
            card.addView(name, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView sum = BC.text(c, TravelSchedules.summary(s), 11.5f, TravelStyle.SUB, false);
            sum.setPadding(0, BC.dp(c, 2f), 0, BC.dp(c, 6f));
            card.addView(sum, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout row = BC.horizontal(c);
            TextView toggle = smallButton(c, s.enabled ? "On" : "Off", s.enabled);
            toggle.setOnClickListener(v -> {
                TravelSchedules.setEnabled(activity.getApplicationContext(), s.id, !s.enabled);
                refreshList();
            });
            row.addView(toggle, BC.margins(BC.lp(BC.dp(c, 66f), BC.dp(c, 34f)), 0, 0, BC.dp(c, 6f), 0));
            TextView run = smallButton(c, "Run now", false);
            run.setOnClickListener(v -> {
                TravelSchedules.runNow(activity.getApplicationContext(), s);
                Toast.makeText(getContext(), Loc.t("Running ") + s.name + Loc.t(" now"), Toast.LENGTH_SHORT).show();
            });
            row.addView(run, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 34f)), 0, 0, BC.dp(c, 6f), 0));
            TextView del = smallButton(c, "Delete", false);
            del.setOnClickListener(v -> {
                TravelSchedules.remove(activity.getApplicationContext(), s.id);
                refreshList();
            });
            row.addView(del, BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 34f)));
            card.addView(row, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            listBox.addView(card, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));
        }
        TravelStyle.sansify(listBox);
    }

    private void saveSchedule() {
        String name = nameField.getText() == null ? "" : nameField.getText().toString().trim();
        TravelSchedules.Schedule s = new TravelSchedules.Schedule();
        s.type = type;
        s.enabled = true;
        s.repeatDaily = repeatDaily;
        s.hour = hour;
        s.minute = minute;
        if (TravelSchedules.TYPE_TELEPORT.equals(type)) {
            if (destPoint == null) {
                String q = destField.getText() == null ? "" : destField.getText().toString().trim();
                double[] c = TravelGeo.parseCoordinates(q);
                if (c != null) {
                    destPoint = new LocationSpoofer.LatLng(c[0], c[1]);
                    destLabel = String.format(Locale.US, "%.5f, %.5f", c[0], c[1]);
                }
            }
            if (destPoint == null) {
                Toast.makeText(getContext(), Loc.t("Find a destination first (address or lat, lon)"), Toast.LENGTH_LONG).show();
                return;
            }
            s.lat = destPoint.lat;
            s.lon = destPoint.lon;
            s.label = destLabel == null || destLabel.isEmpty() ? "Destination" : destLabel;
            s.name = name.isEmpty() ? ("Teleport " + s.label) : name;
        } else {
            if (startPoint == null) {
                String q = startField.getText() == null ? "" : startField.getText().toString().trim();
                double[] c = TravelGeo.parseCoordinates(q);
                if (c != null) {
                    startPoint = new LocationSpoofer.LatLng(c[0], c[1]);
                    startLabel = String.format(Locale.US, "%.5f, %.5f", c[0], c[1]);
                }
            }
            if (endPoint == null) {
                String q = endField.getText() == null ? "" : endField.getText().toString().trim();
                double[] c = TravelGeo.parseCoordinates(q);
                if (c != null) {
                    endPoint = new LocationSpoofer.LatLng(c[0], c[1]);
                    endLabel = String.format(Locale.US, "%.5f, %.5f", c[0], c[1]);
                }
            }
            if (startPoint == null || endPoint == null) {
                Toast.makeText(getContext(), Loc.t("Set both start and end first (Find, saved place or lat, lon)"), Toast.LENGTH_LONG).show();
                return;
            }
            s.startLat = startPoint.lat;
            s.startLon = startPoint.lon;
            s.startLabel = startLabel == null || startLabel.isEmpty() ? "Start" : startLabel;
            s.lat = endPoint.lat;
            s.lon = endPoint.lon;
            s.label = endLabel == null || endLabel.isEmpty() ? "End" : endLabel;
            s.speedKmh = Math.max(5f, Math.min(120f, speedBar.getProgress() + 5f));
            s.loop = loop;
            s.name = name.isEmpty() ? ("Route " + s.startLabel + " → " + s.label) : name;
        }
        TravelSchedules.save(activity.getApplicationContext(), s);
        long next = TravelSchedules.nextTriggerMillis(s, System.currentTimeMillis());
        refreshList();
        resetForm();
        Toast.makeText(getContext(), Loc.t("Schedule saved · next ") + TravelSchedules.timeLabel(s.hour, s.minute)
                + Loc.t(" (") + java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(new java.util.Date(next)) + Loc.t(")"), Toast.LENGTH_LONG).show();
    }

    private void resetForm() {
        nameField.setText(Loc.t(""));
        destField.setText(Loc.t(""));
        startField.setText(Loc.t(""));
        endField.setText(Loc.t(""));
        destPoint = null;
        destLabel = "";
        startPoint = null;
        startLabel = "";
        endPoint = null;
        endLabel = "";
    }
}
