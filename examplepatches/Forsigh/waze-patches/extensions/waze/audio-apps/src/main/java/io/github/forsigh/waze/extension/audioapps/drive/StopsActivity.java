package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Several stops: add places (search by address, or "lat, lon"), order them by hand or let the shortest
 * order be found, then start one trip through all of them. During a drive the screen shows the stops
 * still to come after Waze's current stop, and edits them live.
 */
public final class StopsActivity extends DriveScreen {
    /** The list on screen: the plan before leaving, the queue of the current drive while guided. */
    private final List<Stops.Stop> stops = new ArrayList<>();
    private boolean live;
    private boolean keepLast = true;

    @Override
    protected String title() {
        return T.t("Several stops");
    }

    private static java.lang.ref.WeakReference<StopsActivity> shown;

    @Override
    protected void onResume() {
        super.onResume();
        shown = new java.lang.ref.WeakReference<>(this);
        rebuild();
    }

    @Override
    protected void onPause() {
        super.onPause();
        shown = null;
    }

    /** The trip changed under the open screen (a stop handed to Waze, a drive restarted): show it again. */
    static void refreshIfShown() {
        java.lang.ref.WeakReference<StopsActivity> r = shown;
        final StopsActivity a = r == null ? null : r.get();
        if (a == null) return;
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (!a.isFinishing() && !a.isDestroyed()) a.rebuild();
            }
        });
    }

    @Override
    protected void build() {
        live = Stops.isLiveMode(Stops.guiding(), Stops.navigating());
        stops.clear();
        stops.addAll(live ? Stops.queue() : Stops.plan());
        if (live) buildLive();
        else buildPlan();
    }

    /** During a drive: Waze's stop (removable), the stops coming after it, the destination. */
    private void buildLive() {
        section(T.t("Stops"));
        Stops.Stop now = Stops.current();
        if (now != null) {
            String sub = now.kind == Stops.KIND_FUEL && !now.meta.isEmpty()
                    ? "⛽ " + now.meta : T.t("Current stop");
            LinearLayout row = shell((now.kind == Stops.KIND_FUEL ? "⛽ " : "") + "1. " + now.name, sub);
            row.addView(button("✕", new Runnable() {
                @Override
                public void run() {
                    Stops.removeCurrentStop();
                    rebuild();
                }
            }));
        }
        for (int i = 0; i < stops.size(); i++) stopRow(i);
        String dest = Stops.destinationName();
        if (!dest.isEmpty()) infoRow(T.t("Destination"), dest);
        note(T.t("Manage stops directly from Waze's ETA drawer while driving."));
        linkRow(T.t("Add a stop"), T.t("Address, place or \"lat, lon\""), new Runnable() {
            @Override
            public void run() {
                search();
            }
        });
        if (stops.size() >= 2) {
            linkRow(T.t("Shortest order"), T.t("Reorders the stops for the shortest drive from here."), new Runnable() {
                @Override
                public void run() {
                    Stops.optimiseLiveOrder();
                    rebuild();
                }
            });
        }
        section(T.t("Guidance"));
        linkRow(T.t("Stop the guidance"), "", new Runnable() {
            @Override
            public void run() {
                Stops.finish("stopped by the driver");
                rebuild();
            }
        });
    }

    /** Before leaving: the places of the trip, their order, then one start. */
    private void buildPlan() {
        boolean driving = Stops.navigating();
        section(T.t("Stops"));
        if (stops.isEmpty()) note(T.t("No stop yet. Add the places of your trip."));
        for (int i = 0; i < stops.size(); i++) stopRow(i);
        linkRow(T.t("Add a stop"), T.t("Address, place or \"lat, lon\""), new Runnable() {
            @Override
            public void run() {
                search();
            }
        });

        section(T.t("Order"));
        if (!driving) {
            LinearLayout keep = shell(T.t("Last stop is the destination"), keepLast ? T.t("On") : T.t("Off"));
            keep.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    keepLast = !keepLast;
                    rebuild();
                }
            });
        }
        final boolean fixedEnd = keepLast && !driving;
        linkRow(T.t("Shortest order"), T.t("Reorders the stops for the shortest drive from here."), new Runnable() {
            @Override
            public void run() {
                Location f = Drive.fix;
                double la = f != null ? f.getLatitude() : (stops.isEmpty() ? 0 : stops.get(0).lat);
                double lo = f != null ? f.getLongitude() : (stops.isEmpty() ? 0 : stops.get(0).lon);
                store(Stops.optimise(stops, la, lo, fixedEnd));
                rebuild();
            }
        });

        if (!stops.isEmpty()) {
            section(T.t("Guidance"));
            linkRow(T.t("Start the trip"), driving ? T.t("Stops are added to the current trip.")
                    : T.t("The last stop becomes the destination."), new Runnable() {
                @Override
                public void run() {
                    Stops.startTrip(getApplicationContext(), new ArrayList<>(stops));
                    finish();
                }
            });
            linkRow(T.t("Remove every stop"), "", new Runnable() {
                @Override
                public void run() {
                    store(new ArrayList<Stops.Stop>());
                    rebuild();
                }
            });
        }
    }

    /** Saves the list on screen where it belongs. */
    private void store(List<Stops.Stop> list) {
        if (live && !onScreenIsCurrent()) {
            // Waze took the next stop meanwhile: the edit was made on an old list, show the new one
            rebuild();
            return;
        }
        stops.clear();
        stops.addAll(list);
        if (live) Stops.saveQueue(stops);
        else Stops.savePlan(stops);
    }

    /** True while the live queue still matches the list on screen by name and coordinates. */
    private boolean onScreenIsCurrent() {
        List<Stops.Stop> q = Stops.queue();
        if (q.size() != stops.size()) return false;
        for (int i = 0; i < q.size(); i++) {
            Stops.Stop a = q.get(i), b = stops.get(i);
            if (a == null || b == null) return false;
            if (!a.name.equals(b.name)) return false;
            if (Math.abs(a.lat - b.lat) > 1e-5 || Math.abs(a.lon - b.lon) > 1e-5) return false;
        }
        return true;
    }

    private void stopRow(final int i) {
        Stops.Stop s = stops.get(i);
        int displayNum = live && Stops.current() != null ? i + 2 : i + 1;
        String title = (s.kind == Stops.KIND_FUEL ? "⛽ " : "") + displayNum + ". " + s.name;
        String sub = s.kind == Stops.KIND_FUEL && !s.meta.isEmpty()
                ? s.meta : String.format(Locale.ROOT, "%.5f, %.5f", s.lat, s.lon);
        LinearLayout row = shell(title, sub);
        row.addView(button("↑", new Runnable() {
            @Override
            public void run() {
                if (i > 0) swap(i, i - 1);
            }
        }));
        row.addView(button("↓", new Runnable() {
            @Override
            public void run() {
                if (i < stops.size() - 1) swap(i, i + 1);
            }
        }));
        row.addView(button("✕", new Runnable() {
            @Override
            public void run() {
                List<Stops.Stop> l = new ArrayList<>(stops);
                l.remove(i);
                store(l);
                rebuild();
            }
        }));
    }

    private void swap(int a, int b) {
        List<Stops.Stop> l = new ArrayList<>(stops);
        Stops.Stop t = l.get(a);
        l.set(a, l.get(b));
        l.set(b, t);
        store(l);
        rebuild();
    }

    private TextView button(String label, final Runnable action) {
        TextView b = text(label, 20, palette.accent, true);
        b.setGravity(Gravity.CENTER);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.run();
            }
        });
        return b;
    }

    private void search() {
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        AlertDialog dlg = new AlertDialog.Builder(this, dialogTheme())
                .setTitle(T.t("Add a stop"))
                .setView(DriveUi.wrapInput(this, input, palette.night))
                .setPositiveButton(T.t("Search"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        find(input.getText().toString().trim());
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        DriveUi.styleDialog(this, dlg, palette.night);
    }

    private void find(final String query) {
        if (query.isEmpty()) return;
        double[] ll = parseLatLon(query);
        if (ll != null) {
            add(new Stops.Stop(query, ll[0], ll[1]));
            return;
        }
        if (!Geocoder.isPresent()) {
            note(T.t("No address search on this phone: type \"lat, lon\"."));
            return;
        }
        final Geocoder geo = new Geocoder(this, T.locale());
        Drive.fastIo(new Runnable() {
            @Override
            public void run() {
                List<Address> found = null;
                Location f = Drive.fix;
                if (f != null) {
                    try {
                        // near the car first: a street name exists in many towns
                        double[] box = clampBox(f.getLatitude(), f.getLongitude());
                        found = geo.getFromLocationName(query, 5, box[0], box[1], box[2], box[3]);
                    } catch (Throwable ignored) {
                    }
                }
                if (found == null || found.isEmpty()) {
                    try {
                        found = geo.getFromLocationName(query, 5);
                    } catch (Throwable t) {
                        Drive.log("stops: search failed " + t.getClass().getSimpleName());
                    }
                }
                final List<Address> result = found;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        pick(query, result);
                    }
                });
            }
        });
    }

    private void pick(final String query, final List<Address> result) {
        if (isFinishing() || isDestroyed()) return;
        try {
            if (result == null || result.isEmpty()) {
                AlertDialog dlg = new AlertDialog.Builder(this, dialogTheme())
                        .setMessage(T.t("Nothing found."))
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
                DriveUi.styleDialog(this, dlg, palette.night);
                return;
            }
            final String[] labels = new String[result.size()];
            for (int i = 0; i < labels.length; i++) labels[i] = label(result.get(i), query);
            AlertDialog dlg = new AlertDialog.Builder(this, dialogTheme())
                    .setTitle(query)
                    .setItems(labels, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            Address a = result.get(which);
                            add(new Stops.Stop(labels[which], a.getLatitude(), a.getLongitude()));
                        }
                    })
                    .show();
            DriveUi.styleDialog(this, dlg, palette.night);
        } catch (Throwable ignored) {
        }
    }

    private void add(Stops.Stop s) {
        if (live && Stops.navigating()) {
            Stops.addStop(s, false);
        } else {
            List<Stops.Stop> l = new ArrayList<>(stops);
            l.add(s);
            store(l);
        }
        rebuild();
    }

    /** Clamps a ±1.5°×±2° Geocoder search box around (lat, lon) into valid WGS84 bounds. Pure. */
    static double[] clampBox(double lat, double lon) {
        return new double[] {
                Math.max(-90.0, lat - 1.5),
                Math.max(-180.0, lon - 2.0),
                Math.min(90.0, lat + 1.5),
                Math.min(180.0, lon + 2.0)
        };
    }

    private static String label(Address a, String fallback) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= a.getMaxAddressLineIndex() && i < 2; i++) {
            String line = a.getAddressLine(i);
            if (line != null && !line.isEmpty()) sb.append(sb.length() == 0 ? "" : ", ").append(line);
        }
        if (sb.length() == 0 && a.getFeatureName() != null) sb.append(a.getFeatureName());
        return sb.length() == 0 ? fallback : sb.toString();
    }

    /** "48.85, 2.35" or "48.85 2.35" → {lat, lon}; null otherwise (pure, for tests). */
    static double[] parseLatLon(String s) {
        String[] p = s.trim().split("[,;\\s]+");
        if (p.length != 2) return null;
        try {
            double la = Double.parseDouble(p[0]), lo = Double.parseDouble(p[1]);
            if (la < -90 || la > 90 || lo < -180 || lo > 180) return null;
            return new double[] {la, lo};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
