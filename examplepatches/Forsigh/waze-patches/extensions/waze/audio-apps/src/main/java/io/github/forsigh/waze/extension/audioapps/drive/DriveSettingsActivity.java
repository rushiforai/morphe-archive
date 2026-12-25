package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.forsigh.waze.extension.audioapps.Brand;
import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The driving assistant's settings, opened from the mod's panel. Organised into collapsible
 * categories with active-feature badges so it stays compact and native-feeling.
 */
public final class DriveSettingsActivity extends DriveScreen {
    private static final String SEC_RADARS = "radars";
    private static final String SEC_SPEED = "speed";
    private static final String SEC_TRIP = "trip";
    private static final String SEC_COMFORT = "comfort";
    private static final String SEC_CONVOY = "convoy";
    private static final String SEC_STATS = "stats";

    private final Set<String> expanded = new HashSet<>();
    private boolean initialized;

    @Override
    protected String title() {
        return T.t("Driving assistant");
    }

    @Override
    protected void build() {
        if (!initialized) {
            initialized = true;
            expanded.add(SEC_TRIP); // Trip open by default for quick discovery
        }
        String speedUnit = RadarApi.speedUnit();

        // 1. Speed cameras
        int radActive = (DriveConfig.on(DriveConfig.SECTION) ? 1 : 0)
                + (DriveConfig.num(DriveConfig.RAD_DIST_MODE) == 1 ? 1 : 0)
                + (DriveConfig.on(DriveConfig.CAM_BEEP) && DriveConfig.on(DriveConfig.CAM_ALWAYS) ? 1 : 0);
        if (collapsibleSection(SEC_RADARS, T.t("Speed cameras"), radActive)) {
            choiceRow(T.t("Camera card distance"), DriveConfig.RAD_DIST_MODE,
                    new String[] {T.t("Fixed"), T.t("By speed (motorway, road, town)")}, null);
            if (DriveConfig.num(DriveConfig.RAD_DIST_MODE) == 1) {
                int hwy = DriveConfig.speedHwy();
                int city = DriveConfig.speedCity();
                numberRow(T.f("Motorway (%1$d km/h and more)", hwy), DriveConfig.RAD_DIST_HWY, "m", 200, 2000, 1, false);
                numberRow(T.f("Road (%1$d to %2$d km/h)", city, hwy), DriveConfig.RAD_DIST_ROAD, "m", 200, 2000, 1, false);
                numberRow(T.f("Town (under %1$d km/h)", city), DriveConfig.RAD_DIST_CITY, "m", 200, 2000, 1, false);
                numberRow(T.t("Motorway from"), DriveConfig.RAD_SPEED_HWY, "km/h", 30, 200, 1, false);
                numberRow(T.t("Town below"), DriveConfig.RAD_SPEED_CITY, "km/h", 20, 150, 1, false);
                note(T.t("Speed limits differ by country: set the speed where each category starts."));
            } else {
                numberRow(T.t("Distance"), DriveConfig.RAD_DIST_FIXED, "m", 200, 2000, 1, false);
            }
            choiceRow(T.t("Camera card"), DriveConfig.RAD_CARD_POS,
                    new String[] {T.t("Compact, left side"), T.t("Compact, right side"), T.t("Classic, top")}, null);
            note(T.t("The compact card sits under Waze's top banner, so exits and lanes stay visible."));
            switchRow(T.t("Camera beeps"), T.t("A beep when a camera alert starts, repeated under 500 m while you are over its limit, and when a section's average goes over. Exceeding a road limit never beeps."),
                    DriveConfig.CAM_BEEP, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            if (DriveConfig.on(DriveConfig.CAM_BEEP)) {
                switchRow(T.t("Always sound near cameras"),
                        T.t("Also under the limit: three double beeps 500 m before the camera."),
                        DriveConfig.CAM_ALWAYS, new Runnable() {
                            @Override
                            public void run() {
                                rebuild();
                            }
                        });
                choiceRow(T.t("Camera alert volume"), DriveConfig.CAM_VOL, Sound.camVolumeLabels(), new Runnable() {
                    @Override
                    public void run() {
                        Sound.previewCamera();
                    }
                });
            }
            switchRow(T.t("Section control"),
                    T.t("On an average-speed section: your average, the distance left and the speed to keep."),
                    DriveConfig.SECTION, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
        }

        // 2. Speed
        int spdActive = (DriveConfig.num(DriveConfig.SPEED_OFFSET) != 0 ? 1 : 0)
                + (DriveConfig.num(DriveConfig.PROFILE) != DriveConfig.PROFILE_NONE ? 1 : 0)
                + (DriveConfig.on(DriveConfig.OVER_ON) ? 1 : 0);
        if (collapsibleSection(SEC_SPEED, T.t("Speed"), spdActive)) {
            numberRow(T.t("Speedometer calibration"), DriveConfig.SPEED_OFFSET, speedUnit, -10, 10, 1, true);
            note(T.t("Added to the speed Waze shows, to match the car's own speedometer. Alerts use the true speed."));
            choiceRow(T.t("Limit profile"), DriveConfig.PROFILE, new String[] {T.t("None"), T.t("Young driver"),
                    T.t("Caravan or trailer"), T.t("Motorhome"), T.t("Truck"), T.t("Custom")}, new Runnable() {
                @Override
                public void run() {
                    int p = DriveConfig.num(DriveConfig.PROFILE);
                    if (p != DriveConfig.PROFILE_NONE && p != DriveConfig.PROFILE_CUSTOM) {
                        DriveConfig.set(DriveConfig.PROFILE_CAP, Speedo.presetCap(p));
                    }
                }
            });
            if (DriveConfig.num(DriveConfig.PROFILE) != DriveConfig.PROFILE_NONE) {
                numberRow(T.t("Top speed of the profile"), DriveConfig.PROFILE_CAP, "km/h", 30, 200, 1, false);
                note(T.t("The limit shown never goes above it. Check the rule of your country."));
            }
            switchRow(T.t("Overspeed alerts"), T.t("Alert only when exceeding your chosen margin over the limit."),
                    DriveConfig.OVER_ON, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            if (DriveConfig.on(DriveConfig.OVER_ON)) {
                int mode = DriveConfig.num(DriveConfig.OVER_MODE);
                choiceRow(T.t("Overspeed margin type"), DriveConfig.OVER_MODE,
                        new String[] {T.f("Fixed speed (+%1$s)", speedUnit), T.t("Percentage")}, null);
                if (mode == 1) {
                    numberRow(T.t("Maximum overspeed"), DriveConfig.OVER_VAL, "%", 1, 60, 1, false);
                } else {
                    numberRow(T.t("Maximum overspeed"), DriveConfig.OVER_VAL, speedUnit, 1, 80, 1, false);
                }
            }
        }

        // 3. Trip
        int tripActive = (DriveConfig.on(DriveConfig.WEATHER) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.POLICE_INFO) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.POLICE_CHECK) ? 1 : 0)
                + (DriveConfig.num(DriveConfig.AVOID_CHECKS) > 0 ? 1 : 0)
                + (DriveConfig.on(DriveConfig.JAM_SPEED) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.ROUTES) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.FUEL_ON) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.LONG_TRIP) ? 1 : 0);
        if (collapsibleSection(SEC_TRIP, T.t("Trip"), tripActive)) {
            switchRow(T.t("Weather on the route"), T.t("Ice, snow, fog, hail, storms and strong wind where and when you get there."),
                    DriveConfig.WEATHER, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            switchRow(T.t("Police report details"), T.t("How old a police report on your route is, and when it was last confirmed."),
                    DriveConfig.POLICE_INFO, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            switchRow(T.t("Live police checks"), T.t("Compares police reports with fixed cameras to spot likely mobile checks."),
                    DriveConfig.POLICE_CHECK, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            choiceRow(T.t("Avoid checks and radars"), DriveConfig.AVOID_CHECKS,
                    new String[] {T.t("Off"), T.t("Avoid police checks"), T.t("Avoid checks and radars")}, null);
            switchRow(T.t("Traffic speed in figures"), T.t("The speed of each slowed stretch, on the map."),
                    DriveConfig.JAM_SPEED, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            switchRow(T.t("Route comparison"), T.t("Orders routes (1 Fastest, 2 Economic, 3 Pleasure) with toll and speed-adjusted fuel costs on Waze's route cards."),
                    DriveConfig.ROUTES, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            switchRow(T.t("Fuel stop on the route"), T.t("During a drive, Waze's gas station button asks your range, then adds the best station within reach as a stop: cheapest, fastest or a mix (FR, ES, IT, PT, AT, UK)."),
                    DriveConfig.FUEL_ON, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            if (DriveConfig.on(DriveConfig.FUEL_ON)) {
                distanceKmRow(T.t("Range with a full tank"), DriveConfig.RANGE_KM, 50, 3000);
                note(T.t("A margin of 15% (at least 30 km) is kept for the detour to the station."));
            }
            switchRow(T.t("Long trip breaks"), T.t("A 15-minute break every 2 hours on trips above the threshold, with no question at departure."),
                    DriveConfig.LONG_TRIP, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            if (DriveConfig.on(DriveConfig.LONG_TRIP)) {
                distanceKmRow(T.t("Minimum distance for long trip"), DriveConfig.LONG_TRIP_MIN_KM, 30, 1000);
            }
            if (DriveConfig.on(DriveConfig.FUEL_ON) || DriveConfig.on(DriveConfig.ROUTES)) {
                choiceRow(T.t("Fuel"), DriveConfig.FUEL_TYPE, new String[] {T.t("Diesel"), T.t("Petrol E10"), T.t("Petrol 95 (E5)"),
                        T.t("Petrol 98"), T.t("LPG"), "E85"}, null);
            }
            note(T.t("Use Waze's own \"Add a stop\" button to chain several stops seamlessly."));
            linkRow(T.t("Several stops"), stopsSummary(), new Runnable() {
                @Override
                public void run() {
                    open(StopsActivity.class);
                }
            });
        }

        // 4. Comfort
        int comfActive = (DriveConfig.on(DriveConfig.TUNNEL) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.WALK) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.DUCK) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.UNLOCK) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.AA_LISTS) ? 1 : 0)
                + (DriveConfig.on(DriveConfig.GHOST) ? 1 : 0);
        if (collapsibleSection(SEC_COMFORT, T.t("Comfort"), comfActive)) {
            switchRow(T.t("Tunnel continuity"), T.t("When the GPS is lost, the position goes on from the speed and the phone's gyroscope."),
                    DriveConfig.TUNNEL, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            switchRow(T.t("End of the trip on foot"), T.t("Parked short of the destination: offers to open the walking route."),
                    DriveConfig.WALK, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            switchRow(T.t("Lower the music by alert type"), T.t("Choose which sounds lower your music."), DriveConfig.DUCK, new Runnable() {
                @Override
                public void run() {
                    rebuild();
                }
            });
            if (DriveConfig.on(DriveConfig.DUCK)) {
                switchRow(T.t("Directions"), null, DriveConfig.DUCK_PREFIX + Sound.NAV, null);
                switchRow(T.t("Speed cameras"), null, DriveConfig.DUCK_PREFIX + Sound.CAMERA, null);
                switchRow(T.t("Police"), null, DriveConfig.DUCK_PREFIX + Sound.POLICE, null);
                switchRow(T.t("Hazards"), null, DriveConfig.DUCK_PREFIX + Sound.HAZARD, null);
                switchRow(T.t("Traffic"), null, DriveConfig.DUCK_PREFIX + Sound.TRAFFIC, null);
                switchRow(T.t("Other sounds"), null, DriveConfig.DUCK_PREFIX + Sound.OTHER, null);
            }
            switchRow(T.t("Typing and search while driving"), T.t("No keyboard or search lock while moving. Waze restarts to apply."),
                    DriveConfig.UNLOCK, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                            promptRestart();
                        }
                    });
            switchRow(T.t("Full lists in the car"), T.t("Asks Android Auto for longer lists; the car may still cap them."),
                    DriveConfig.AA_LISTS, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            switchRow(T.t("Ghost mode"), T.t("Invisible to other Wazers, no location sent in the background. Waze restarts to apply."),
                    DriveConfig.GHOST, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                            promptRestart();
                        }
                    });
        }

        // 5. Convoy
        int convoyActive = Convoy.ready() ? 1 : 0;
        if (collapsibleSection(SEC_CONVOY, T.t("Convoy"), convoyActive)) {
            switchRow(T.t("Convoy"), T.t("Friends with the same code see each other on the map. Encrypted, no account."),
                    DriveConfig.CONVOY, new Runnable() {
                        @Override
                        public void run() {
                            rebuild();
                        }
                    });
            linkRow(T.t("Create & share convoy code"),
                    T.t("Creates a code, or takes the one you have, and shares it with your friends."),
                    new Runnable() {
                        @Override
                        public void run() {
                            shareConvoyCode();
                        }
                    });
            String codeHint = T.t("At least 12 letters or digits, the same for everyone");
            textRow(T.t("Convoy code"), DriveConfig.CONVOY_CODE, codeHint, null);
            textRow(T.t("Your name in the convoy"), DriveConfig.CONVOY_NAME, T.t("Shown to the others"), null);
            String code = DriveConfig.text(DriveConfig.CONVOY_CODE);
            if (!code.isEmpty() && !Convoy.usable(code)) {
                note(T.t("This code is too easy to guess. Create a new one to use the convoy."));
            } else if (code.isEmpty() && DriveConfig.on(DriveConfig.CONVOY)) {
                note(T.t("Convoy code") + ": " + codeHint);
            } else if (DriveConfig.on(DriveConfig.CONVOY)) {
                note(Convoy.connected() ? T.f("Connected · %1$d other members seen", Convoy.members()) : T.t("Not connected yet"));
            }
        }

        // 6. Statistics
        int statsActive = DriveConfig.on(DriveConfig.STATS) ? 1 : 0;
        if (collapsibleSection(SEC_STATS, T.t("Statistics"), statsActive)) {
            switchRow(T.t("Personal statistics"), T.t("Kept on this phone only."), DriveConfig.STATS, new Runnable() {
                @Override
                public void run() {
                    rebuild();
                }
            });
            if (DriveConfig.on(DriveConfig.STATS)) statistics();
        }
    }

    /** Collapsible Waze-styled category header with active-feature count chip and chevron. */
    private boolean collapsibleSection(final String id, String label, int activeCount) {
        final boolean isOpen = expanded.contains(id);
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(DriveUi.cardSurface(palette.night));
        header.setBackground(bg);
        header.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(dp(16), dp(10), dp(16), dp(2));

        TextView titleTv = text(label, 16, palette.text, true);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (activeCount > 0) {
            TextView badge = DriveUi.chip(this, T.f("%1$d active", activeCount), DriveUi.accent(palette.night), Color.WHITE);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.rightMargin = dp(10);
            header.addView(badge, blp);
        }

        TextView chevron = text(isOpen ? "▾" : "▸", 18, palette.muted, true);
        header.addView(chevron);

        header.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (expanded.contains(id)) expanded.remove(id);
                else expanded.add(id);
                rebuild();
            }
        });
        list.addView(header, hlp);
        return isOpen;
    }

    private void shareConvoyCode() {
        String saved = DriveConfig.text(DriveConfig.CONVOY_CODE);
        String code = Convoy.codeToShare(saved);
        if (!code.equals(saved)) DriveConfig.set(DriveConfig.CONVOY_CODE, code);
        if (!DriveConfig.on(DriveConfig.CONVOY)) {
            DriveConfig.set(DriveConfig.CONVOY, true);
        }
        rebuild();
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, T.f("Join my Waze convoy with code: %1$s", code));
            startActivity(Intent.createChooser(send, T.t("Convoy")));
        } catch (Throwable ignored) {
        }
    }

    private void promptRestart() {
        if (isFinishing() || isDestroyed()) return;
        try {
            if (Drive.carUp()) {
                // a restart under Android Auto leaves the car map frozen until the phone reconnects
                AlertDialog dlg = new AlertDialog.Builder(this, dialogTheme())
                        .setTitle(T.t("Restart Waze to apply"))
                        .setMessage(T.t("Android Auto is connected: restarting now would freeze the car map. Restart Waze once the car is disconnected."))
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
                DriveUi.styleDialog(this, dlg, palette.night);
                return;
            }
            AlertDialog dlg = new AlertDialog.Builder(this, dialogTheme())
                    .setTitle(T.t("Restart Waze to apply"))
                    .setMessage(T.t("This setting takes effect after restarting Waze."))
                    .setPositiveButton(T.t("Restart now"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            restartWaze();
                        }
                    })
                    .setNegativeButton(T.t("Later"), null)
                    .show();
            DriveUi.styleDialog(this, dlg, palette.night);
        } catch (Throwable ignored) {
        }
    }

    private void restartWaze() {
        try {
            android.content.SharedPreferences p = DriveConfig.prefs();
            if (p != null) p.edit().commit(); // flush pending async apply() before process exit
        } catch (Throwable ignored) {
        }
        try {
            android.content.Context app = getApplicationContext();
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch != null && launch.getComponent() != null) {
                app.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
            } else if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                app.startActivity(launch);
            }
        } catch (Throwable ignored) {
        }
        System.exit(0);
    }

    private String stopsSummary() {
        if (Stops.guiding()) {
            return T.f("Queued stops (%1$d)", liveStopsCount(Stops.current() != null, Stops.queue().size()));
        }
        List<Stops.Stop> s = Stops.plan();
        if (s.isEmpty()) return T.t("Plan a trip with several stops.");
        return T.f("%1$d stops planned", s.size());
    }

    /** Remaining stops on a live trip: Waze's current stop plus the queue. Pure. */
    static int liveStopsCount(boolean hasCurrent, int queueSize) {
        return Math.max(0, queueSize) + (hasCurrent ? 1 : 0);
    }

    private void statistics() {
        List<String> months = Stats.months();
        if (months.isEmpty()) {
            note(T.t("No trip recorded yet."));
            return;
        }
        for (int i = 0; i < months.size() && i < 6; i++) {
            String m = months.get(i);
            TextView monthTv = text(m, 13, palette.muted, true);
            monthTv.setPadding(dp(20), dp(12), dp(20), dp(4));
            list.addView(monthTv);

            LinearLayout grid = new LinearLayout(this);
            grid.setOrientation(LinearLayout.VERTICAL);
            grid.setPadding(dp(16), 0, dp(16), dp(4));

            LinearLayout r1 = metricRow(
                    RadarApi.distance((int) Stats.value(m, Stats.KM)), T.t("Distance"),
                    Routes.duration((long) Stats.value(m, Stats.DRIVE)), T.t("Driving time"));
            LinearLayout r2 = metricRow(
                    Routes.duration((long) Stats.value(m, Stats.JAM)), T.t("in traffic"),
                    String.valueOf((int) Stats.value(m, Stats.CAMS)), T.t("Speed cameras"));
            LinearLayout r3 = metricRow(
                    RadarApi.speed((int) Stats.value(m, Stats.TOP)) + " " + RadarApi.speedUnit(), T.t("Top speed"),
                    String.valueOf((int) Stats.value(m, Stats.TRIPS)), T.t("trips"));
            LinearLayout r4 = metricRow(
                    Routes.duration((long) Stats.value(m, Stats.OVER)), T.t("Over the limit"),
                    String.valueOf((int) Stats.value(m, Stats.SECTIONS)), T.t("Sections"));
            grid.addView(r1);
            grid.addView(r2);
            grid.addView(r3);
            grid.addView(r4);
            list.addView(grid);
        }
        linkRow(T.t("Reset the statistics"), "", new Runnable() {
            @Override
            public void run() {
                AlertDialog dlg = new AlertDialog.Builder(DriveSettingsActivity.this, dialogTheme())
                        .setTitle(T.t("Reset the statistics"))
                        .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                Stats.reset();
                                rebuild();
                            }
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
                DriveUi.styleDialog(DriveSettingsActivity.this, dlg, palette.night);
            }
        });
    }

    private LinearLayout metricRow(String val1, String lbl1, String val2, String lbl2) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams c1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c1.setMargins(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams c2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c2.setMargins(dp(4), dp(4), dp(4), dp(4));
        row.addView(metricCard(val1, lbl1), c1);
        row.addView(metricCard(val2, lbl2), c2);
        return row;
    }

    private LinearLayout metricCard(String value, String label) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        bg.setColor(DriveUi.cardSurface(palette.night));
        card.setBackground(bg);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        TextView v = text(value, 16, DriveUi.accent(palette.night), true);
        v.setSingleLine(true);
        TextView l = text(label, 12, palette.muted, false);
        l.setPadding(0, dp(2), 0, 0);
        card.addView(v);
        card.addView(l);
        return card;
    }

    private void open(Class<?> screen) {
        try {
            Intent i = Brand.carry(new Intent(this, screen), palette);
            startActivity(i);
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null && list.getChildCount() > 0) rebuild();
    }
}
