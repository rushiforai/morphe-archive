/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, Vietnam time (Asia/Ho_Chi_Minh).
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Locale;
import java.util.TimeZone;

/** Farm & check-in dashboard, region-time scheduler, local Coins/Xu journal, and AGPL-3.0 legal notice. */
public class ShopeeFarmActivity extends Activity {
    static final String PREF = "morphe_shopee_farm";
    static final String CHANNEL = "shopee_farm_daily";
    static final String ACTION_AUTO_DAILY = "me.toidicakhia.shopee.FARM_AUTO_DAILY";
    static final String ACTION_REMINDER = "me.toidicakhia.shopee.FARM_REMINDER";
    static final String SHORTCUT_ID = "shopee_farm";
    static final int NOTIFY = 34917;
    static final int NOTIFY_REMINDER = NOTIFY + 1;
    static final int PERMISSION_REMINDER = 34918;
    static final int PERMISSION_DAILY = 34919;

    private static final String UPSTREAM_URL = "https://github.com/nityanantan23/nity-mods";
    private static final String LICENSE_URL =
            "https://github.com/toidicakhia/morphe-app-patches/blob/main/LICENSES/AGPL-3.0-or-later.txt";

    private static final int BG = 0xfff4f7f4;
    private static final int TEXT = 0xff183224;
    private static final int MUTED = 0xff5d7163;
    private static final int ACCENT = 0xff244a32;
    private static final int WARN_BG = 0xfffff4f2;
    private static final int WARN_BORDER = 0xfff0c2bc;
    private static final int WARN_TEXT = 0xff8a1c13;
    private static final int WARN_MUTED = 0xff6b2a24;

    private static final String RISK_WARNING_KEY = "riskWarningAccepted";
    private static final String RISK_WARNING_TITLE = "Unofficial Shopee patches";
    private static final String RISK_WARNING_TEXT =
            "These patches are unofficial and not affiliated with Shopee. Automated Farm/check-in "
                    + "actions, certificate-pinning/root/update bypasses, and telemetry changes may "
                    + "violate Shopee's terms of service and can lead to account restrictions or "
                    + "permanent suspension. Use them at your own risk, preferably on an account "
                    + "you can afford to lose.";

    private ScrollView scrollView;
    private int savedScrollY;
    private LinearLayout content;

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    private String today() {
        return ShopeeFarmDailyPolicy.day(
                System.currentTimeMillis(),
                ShopeeFarmDailyPolicy.zoneFor(getPackageName())
        );
    }

    private static JSONArray entries(Context context) {
        try {
            return new JSONArray(prefs(context).getString("entries", "[]"));
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }

    static boolean openCoins(Context context) {
        if (context == null) return false;
        try {
            ShopeeFarmPolicy.Region region = ShopeeFarmPolicy.regionFor(context.getPackageName());
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(region.coinsUrl))
                    .setPackage(region.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception ignored) {
            Toast.makeText(context, "Could not open Shopee Coins.", Toast.LENGTH_LONG).show();
            return false;
        }
    }

    public static void install(Context context) {
        if (!ShopeeFarmFeatures.isMainProcess(context)) return;
        ShopeeFarmRunner.install(context);
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (Build.VERSION.SDK_INT >= 25) {
                    ShortcutManager shortcuts = app.getSystemService(ShortcutManager.class);
                    if (shortcuts != null) {
                        Intent intent = new Intent(app, ShopeeFarmActivity.class)
                                .setAction(Intent.ACTION_VIEW);
                        ShortcutInfo.Builder builder = new ShortcutInfo.Builder(app, SHORTCUT_ID)
                                .setShortLabel("Shopee Farm")
                                .setLongLabel("Shopee Farm assistant")
                                .setIntent(intent);
                        int icon = app.getApplicationInfo().icon;
                        if (icon != 0) {
                            builder.setIcon(Icon.createWithResource(app, icon));
                        }
                        shortcuts.addDynamicShortcuts(Collections.singletonList(builder.build()));
                    }
                }
                if (prefs(app).getBoolean("reminder", false) || prefs(app).getBoolean("autoDaily", false)) {
                    schedule(app);
                }
            } catch (Exception ignored) {
            }
        });
    }

    private static PendingIntent alarmIntent(Context context, String action, int requestCode) {
        Intent intent = new Intent(context, ShopeeFarmReceiver.class).setAction(action);
        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static void scheduleOne(
            Context context,
            AlarmManager manager,
            boolean enabled,
            String action,
            int requestCode,
            String hourKey,
            String minuteKey
    ) {
        PendingIntent pending = alarmIntent(context, action, requestCode);
        manager.cancel(pending);
        SharedPreferences p = prefs(context);
        if (!enabled || !ShopeeFarmFeatures.isDailyScheduleEnabled(context)) {
            p.edit().remove(plannedKey(action)).apply();
            return;
        }

        long now = System.currentTimeMillis();
        TimeZone zone = ShopeeFarmDailyPolicy.zoneFor(context.getPackageName());
        long triggerAt = ShopeeFarmDailyPolicy.trigger(
                now,
                p.getLong(plannedKey(action), 0L),
                p.getInt(hourKey, 9),
                p.getInt(minuteKey, 0),
                zone
        );
        p.edit().putLong(plannedKey(action), triggerAt).apply();
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
    }

    /** The time of the alarm that is set and not delivered yet. */
    private static String plannedKey(String action) {
        return "planned." + action;
    }

    static void schedule(Context context) {
        if (context == null) return;
        AlarmManager manager = (AlarmManager) context.getSystemService(ALARM_SERVICE);
        if (manager == null) return;
        SharedPreferences p = prefs(context);
        scheduleOne(context, manager, p.getBoolean("autoDaily", false),
                ACTION_AUTO_DAILY, NOTIFY, "autoHour", "autoMinute");
        scheduleOne(context, manager, p.getBoolean("reminder", false),
                ACTION_REMINDER, NOTIFY_REMINDER, "hour", "minute");
    }

    private static void rescheduleSingle(Context context, boolean isAuto) {
        if (context == null) return;
        AlarmManager manager = (AlarmManager) context.getSystemService(ALARM_SERVICE);
        if (manager == null) return;
        SharedPreferences p = prefs(context);
        if (isAuto) {
            scheduleOne(context, manager, p.getBoolean("autoDaily", false),
                    ACTION_AUTO_DAILY, NOTIFY, "autoHour", "autoMinute");
        } else {
            scheduleOne(context, manager, p.getBoolean("reminder", false),
                    ACTION_REMINDER, NOTIFY_REMINDER, "hour", "minute");
        }
    }

    static void notifyReminder(Context context, String action) {
        if (context == null) return;
        if (!ShopeeFarmFeatures.isDailyScheduleEnabled(context)) return;
        boolean isAuto = ACTION_AUTO_DAILY.equals(action);
        boolean isReminder = ACTION_REMINDER.equals(action);
        if (!isAuto && !isReminder) return;

        SharedPreferences p = prefs(context);
        long planned = p.getLong(plannedKey(action), 0L);
        TimeZone zone = ShopeeFarmDailyPolicy.zoneFor(context.getPackageName());
        p.edit().remove(plannedKey(action)).apply();
        if (!ShopeeFarmDailyPolicy.isDeliveryDue(System.currentTimeMillis(), planned, zone)
                || (isAuto ? !p.getBoolean("autoDaily", false) : !p.getBoolean("reminder", false))) {
            rescheduleSingle(context, isAuto);
            return;
        }

        if (Build.VERSION.SDK_INT >= 33
                && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            rescheduleSingle(context, isAuto);
            return;
        }
        NotificationManager manager = (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                    new NotificationChannel(CHANNEL, "Daily Farm reminder", NotificationManager.IMPORTANCE_DEFAULT)
            );
        }
        int notifyId = isAuto ? NOTIFY : NOTIFY_REMINDER;
        PendingIntent open = PendingIntent.getActivity(
                context,
                notifyId,
                new Intent(context, ShopeeFarmActivity.class).setAction(Intent.ACTION_VIEW),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL)
                : new Notification.Builder(context);
        ShopeeFarmPolicy.Region region = ShopeeFarmPolicy.regionFor(context.getPackageName());
        String message = isAuto
                ? "Daily Farm session queued (" + region.countryName + " time). Open Shopee on your unlocked phone to run."
                : "Check Shopee Farm and record any " + region.currency + " earned.";
        builder.setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Shopee Farm assistant")
                .setContentText(message)
                .setContentIntent(open)
                .setAutoCancel(true);
        manager.notify(notifyId, builder.build());
        rescheduleSingle(context, isAuto);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= 26) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(flags);
        if (!prefs(this).getBoolean(RISK_WARNING_KEY, false)) {
            showRiskWarningDialog();
        }
    }

    private void showRiskWarningDialog() {
        new AlertDialog.Builder(this)
                .setTitle(RISK_WARNING_TITLE)
                .setMessage(RISK_WARNING_TEXT)
                .setCancelable(false)
                .setNegativeButton("Cancel", (dialog, which) -> finish())
                .setPositiveButton("I understand", (dialog, which) ->
                        prefs(this).edit().putBoolean(RISK_WARNING_KEY, true).apply())
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(dp(3), 1f);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private void space(LinearLayout parent, int height) {
        View view = new View(this);
        parent.addView(view, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(19), dp(20), dp(19));
        box.setBackground(background(Color.WHITE, 20));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(16);
        content.addView(box, params);
        return box;
    }

    private Button button(String label, Runnable action, boolean primary) {
        Button view = new Button(this);
        view.setText(label);
        view.setAllCaps(false);
        view.setTextSize(15);
        view.setTextColor(primary ? Color.WHITE : TEXT);
        view.setBackground(background(primary ? ACCENT : 0xffe8f0e9, 14));
        view.setMinHeight(dp(50));
        view.setPadding(dp(12), dp(10), dp(12), dp(10));
        view.setOnClickListener(v -> action.run());
        return view;
    }

    private void addButton(LinearLayout parent, String label, Runnable action, boolean primary) {
        space(parent, 12);
        parent.addView(
                button(label, action, primary),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(52))
        );
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {
            Toast.makeText(this, "Could not open link.", Toast.LENGTH_SHORT).show();
        }
    }

    private void render() {
        if (scrollView != null) {
            savedScrollY = scrollView.getScrollY();
        }
        final int targetY = savedScrollY;
        ShopeeFarmPolicy.Region region = ShopeeFarmPolicy.regionFor(getPackageName());

        ScrollView scroll = new ScrollView(this);
        scrollView = scroll;
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(24), dp(22), dp(36));
        scroll.addView(content);
        setContentView(scroll);

        content.addView(text("SHOPEE " + region.code + " · FARM & CHECK-IN", 11, MUTED, true));
        space(content, 10);
        content.addView(text("Shopee Farm assistant", 28, TEXT, true));
        space(content, 6);
        content.addView(text(
                "In-app Farm runner, " + region.countryName + " time schedule, and local " + region.currency + " journal.",
                14, MUTED, false
        ));
        space(content, 24);

        // Warning card: visible on every dashboard visit, after one-time acknowledgement.
        LinearLayout warning = new LinearLayout(this);
        warning.setOrientation(LinearLayout.VERTICAL);
        warning.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable warningBg = background(WARN_BG, 16);
        warningBg.setStroke(dp(1), WARN_BORDER);
        warning.setBackground(warningBg);
        LinearLayout.LayoutParams warningParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        warningParams.bottomMargin = dp(16);
        content.addView(warning, warningParams);
        warning.addView(text(RISK_WARNING_TITLE, 15, WARN_TEXT, true));
        space(warning, 6);
        warning.addView(text(RISK_WARNING_TEXT, 12, WARN_MUTED, false));

        // Card 1: Shopee Farm runner
        int maxActions = ShopeeFarmFeatures.isFriendsEnabled(this) ? 16 : 8;
        LinearLayout runnerCard = card();
        runnerCard.addView(text("Shopee Farm runner", 18, TEXT, true));
        space(runnerCard, 8);
        runnerCard.addView(text(
                "Runs harvest, free " + region.currency + " seed selection, and watering inside " + region.appName
                        + ". Stops after 90 seconds, "
                        + maxActions
                        + " actions, captcha, unusual activity, or any unknown dialog.",
                13, MUTED, false
        ));
        space(runnerCard, 10);
        runnerCard.addView(text(ShopeeFarmFeatures.summary(this), 12, MUTED, false));
        space(runnerCard, 10);
        runnerCard.addView(text(ShopeeFarmRunner.status(this), 13, TEXT, true));
        addButton(runnerCard, "Start Farm runner", () -> ShopeeFarmRunner.begin(this, true), true);
        addButton(runnerCard, "Start on open Farm page", () -> ShopeeFarmRunner.begin(this, false), false);
        addButton(runnerCard, "Open Shopee Coins", () -> openCoins(this), false);
        addButton(runnerCard, "Stop runner", () -> {
            ShopeeFarmRunner.stop("Stopped by you");
            render();
        }, false);
        space(runnerCard, 8);
        runnerCard.addView(text(
                "Uses Shopee’s live views and allowlisted " + region.farmHost
                        + "/farm/ WebView. No Accessibility permission, screenshots, paid purchases, or balance edits.",
                12, MUTED, false
        ));

        // Card 2: Manual daily check-in record
        SharedPreferences checkinPrefs = prefs(this);
        String todayDate = today();
        String checkedDate = checkinPrefs.getString("checkedDate", "");
        boolean checkedToday = todayDate.equals(checkedDate);
        LinearLayout checkinCard = card();
        checkinCard.addView(text("Manual daily check-in record", 18, TEXT, true));
        space(checkinCard, 6);
        checkinCard.addView(text(
                "Local record only. Separate from your Shopee account check-in status and not overwritten by the runner.",
                13, MUTED, false
        ));
        space(checkinCard, 10);
        checkinCard.addView(text(
                checkedToday
                        ? "Checked today (" + todayDate + " " + region.code + ")"
                        : "Not marked checked today (" + todayDate + " " + region.code + ")",
                14, TEXT, true
        ));
        if (!checkedToday && !checkedDate.isEmpty()) {
            checkinCard.addView(text("Last marked checked: " + checkedDate, 12, MUTED, false));
        }
        addButton(
                checkinCard,
                checkedToday ? "Undo today's check-in record" : "Mark as checked",
                () -> {
                    prefs(this).edit().putString("checkedDate", checkedToday ? "" : todayDate).apply();
                    render();
                },
                !checkedToday
        );

        // Card 3: Daily Farm schedule (region time)
        if (ShopeeFarmFeatures.isDailyScheduleEnabled(this)) {
            SharedPreferences p = prefs(this);
            LinearLayout scheduleCard = card();
            scheduleCard.addView(text("Daily Farm schedule (" + region.countryName + " time)", 18, TEXT, true));
            space(scheduleCard, 8);
            scheduleCard.addView(text(
                    region.timeZoneId + " (" + region.utcOffset
                            + "). Runs once per day after your chosen time when Shopee is visible and unlocked. "
                            + "Changing the time does not reset an attempt already made today.",
                    13, MUTED, false
            ));

            Switch autoSwitch = new Switch(this);
            autoSwitch.setText("Automatic daily Farm session");
            autoSwitch.setTextColor(TEXT);
            autoSwitch.setPadding(0, dp(14), 0, dp(10));
            autoSwitch.setChecked(p.getBoolean("autoDaily", false));
            scheduleCard.addView(autoSwitch);
            autoSwitch.setOnCheckedChangeListener((view, value) -> {
                if (value
                        && Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_DAILY);
                    return;
                }
                prefs(this).edit().putBoolean("autoDaily", value).apply();
                schedule(this);
            });

            int autoHour = p.getInt("autoHour", 9);
            int autoMinute = p.getInt("autoMinute", 0);
            addButton(
                    scheduleCard,
                    String.format(Locale.US, "Daily run time · %02d:%02d " + region.code, autoHour, autoMinute),
                    () -> new TimePickerDialog(
                            this,
                            (picker, hour, minute) -> {
                                prefs(this).edit().putInt("autoHour", hour).putInt("autoMinute", minute).apply();
                                schedule(this);
                                render();
                            },
                            autoHour,
                            autoMinute,
                            true
                    ).show(),
                    false
            );

            Switch reminderSwitch = new Switch(this);
            reminderSwitch.setText("Daily local reminder notification");
            reminderSwitch.setTextColor(TEXT);
            reminderSwitch.setPadding(0, dp(16), 0, dp(8));
            reminderSwitch.setChecked(p.getBoolean("reminder", false));
            scheduleCard.addView(reminderSwitch);
            reminderSwitch.setOnCheckedChangeListener((view, value) -> {
                if (value
                        && Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REMINDER);
                    return;
                }
                prefs(this).edit().putBoolean("reminder", value).apply();
                schedule(this);
            });

            int reminderHour = p.getInt("hour", 9);
            int reminderMinute = p.getInt("minute", 0);
            addButton(
                    scheduleCard,
                    String.format(Locale.US, "Reminder time · %02d:%02d " + region.code, reminderHour, reminderMinute),
                    () -> new TimePickerDialog(
                            this,
                            (picker, hour, minute) -> {
                                prefs(this).edit().putInt("hour", hour).putInt("minute", minute).apply();
                                schedule(this);
                                render();
                            },
                            reminderHour,
                            reminderMinute,
                            true
                    ).show(),
                    false
            );
        }

        // Card 4: Manual Coins/Xu journal
        LinearLayout journal = card();
        journal.addView(text("Manual " + region.currency + " journal", 18, TEXT, true));
        space(journal, 6);
        journal.addView(text(
                "Local records only. Separate from your Shopee account " + region.currency + " balance.",
                13, MUTED, false
        ));
        JSONArray rows = entries(this);
        long total = 0L;
        long todayTotal = 0L;
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row != null) {
                long amount = row.optLong("amount");
                total += amount;
                if (todayDate.equals(row.optString("date"))) {
                    todayTotal += amount;
                }
            }
        }
        space(journal, 16);
        journal.addView(text(total + " " + region.currency + " recorded", 29, TEXT, true));
        journal.addView(text(
                "Today (" + todayDate + " " + region.code + "): " + todayTotal + " · Earned minus spent",
                12, MUTED, false
        ));
        addButton(journal, "Record " + region.currency + " earned", () -> showEntryDialog(false), true);
        addButton(journal, "Record " + region.currency + " spent", () -> showEntryDialog(true), false);
        if (rows.length() > 0) {
            space(journal, 18);
            journal.addView(text("Recent entries", 13, MUTED, true));
            for (int i = rows.length() - 1; i >= Math.max(0, rows.length() - 12); i--) {
                JSONObject row = rows.optJSONObject(i);
                if (row == null) continue;
                space(journal, 12);
                long amount = row.optLong("amount");
                journal.addView(text(
                        (amount > 0 ? "+" : "") + amount + " " + region.currency + " · "
                                + row.optString("note", region.currency),
                        14, TEXT, true
                ));
                journal.addView(text(row.optString("date"), 11, MUTED, false));
            }
            addButton(journal, "Remove last journal entry", () -> new AlertDialog.Builder(this)
                    .setTitle("Remove last entry?")
                    .setMessage("This changes only this local journal.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Remove", (dialog, which) -> {
                        JSONArray kept = entries(this);
                        if (kept.length() > 0) {
                            kept.remove(kept.length() - 1);
                            prefs(this).edit().putString("entries", kept.toString()).apply();
                        }
                        render();
                    })
                    .show(), false);
        }

        // Card 5: Official Shopee guides
        LinearLayout guides = card();
        guides.addView(text("Official " + region.appName + " guides", 18, TEXT, true));
        space(guides, 6);
        guides.addView(text("Verified " + region.helpHost + " articles opened in your browser.", 13, MUTED, false));
        addButton(guides, "Daily check-in guide", () -> openUrl(region.helpCheckinUrl), false);
        addButton(guides, region.appName + " " + region.currency + " FAQ", () -> openUrl(region.helpCoinsFaqUrl), false);
        addButton(guides, "Shopee Prizes & Farm guide", () -> openUrl(region.helpPrizesUrl), false);

        // Card 6: About & License (AGPL-3.0 §5(d))
        LinearLayout about = card();
        about.addView(text("About & License", 18, TEXT, true));
        space(about, 8);
        about.addView(text(
                "Based on Nity Mods — Copyright (C) 2026 Nityanantan (nityanantan23/nity-mods). Ported for Shopee VN/PH in 2026 by toidicakhia (morphe-app-patches).\n\n"
                        + "This program comes with ABSOLUTELY NO WARRANTY. Licensed under GNU AGPL-3.0-or-later (combined with GPL-3.0 under §13); you may redistribute and modify it under those terms.",
                13, MUTED, false
        ));
        addButton(about, "View Nity Mods (upstream)", () -> openUrl(UPSTREAM_URL), false);
        addButton(about, "View AGPL-3.0 license", () -> openUrl(LICENSE_URL), false);

        content.addView(text(
                "Open this dashboard again by long-pressing the Shopee icon and choosing Shopee Farm, or tapping the FARM button inside Shopee. Records stay in this app's private storage.",
                12, MUTED, false
        ));

        if (targetY > 0) {
            scroll.post(() -> scroll.scrollTo(0, targetY));
        }
    }

    private AlertDialog showEntryDialog(boolean spent) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(22), dp(10), dp(22), 0);

        EditText amountInput = new EditText(this);
        ShopeeFarmPolicy.Region region = ShopeeFarmPolicy.regionFor(getPackageName());
        amountInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        amountInput.setHint("Number of " + region.currency);
        form.addView(amountInput);

        EditText noteInput = new EditText(this);
        noteInput.setHint(spent ? "Where you spent it (optional)" : "How you earned it (optional)");
        noteInput.setSingleLine(true);
        form.addView(noteInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(spent ? "Record " + region.currency + " spent" : "Record " + region.currency + " earned")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                long value = Long.parseLong(amountInput.getText().toString().trim());
                if (value < 1L || value > 10_000_000L) throw new IllegalArgumentException();
                JSONArray rows = entries(this);
                if (rows.length() >= 2000) {
                    Toast.makeText(this, "Journal limit reached (2,000 entries).", Toast.LENGTH_LONG).show();
                    return;
                }
                JSONObject row = new JSONObject();
                row.put("amount", spent ? -value : value);
                row.put("date", today());
                String memo = noteInput.getText().toString().trim();
                row.put("note", memo.isEmpty() ? (spent ? "Spent" : "Earned") : memo.substring(0, Math.min(100, memo.length())));
                rows.put(row);
                prefs(this).edit().putString("entries", rows.toString()).apply();
                dialog.dismiss();
                render();
            } catch (Exception ignored) {
                amountInput.setError("Enter 1–10,000,000 " + region.currency);
            }
        }));
        dialog.show();
        return dialog;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REMINDER || requestCode == PERMISSION_DAILY) {
            boolean allowed = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            String key = requestCode == PERMISSION_DAILY ? "autoDaily" : "reminder";
            prefs(this).edit().putBoolean(key, allowed).apply();
            schedule(this);
            render();
            if (!allowed) {
                Toast.makeText(
                        this,
                        requestCode == PERMISSION_DAILY
                                ? "Allow notifications in app settings to enable daily schedule alerts."
                                : "Allow notifications in app settings to use reminders.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}
