package dev.roa.extension.github;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

/**
 * Menú de ajustes de Roa's Patches con estética system24 (paneles con leyenda y badges [ on ] / [ off ]).
 * Solo muestra opciones correspondientes a los parches realmente aplicados en el APK.
 */
public final class RoaSettingsDialog {
    private static final String[] DOCK_POSITIONS = {"bottom_right", "top_right", "bottom_left"};

    public static void show(Activity activity, Runnable onChanged) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            RoaSettings.init(activity);
            ScrollView scroll = new ScrollView(activity);
            scroll.setBackgroundColor(MochaUi.CRUST);
            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            int pad = MochaUi.dp(activity, 10);
            body.setPadding(pad, pad, pad, pad);
            scroll.addView(body);

            boolean hasTrending = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_TRENDING);
            boolean hasWeb = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE);
            boolean hasDock = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DOCK);
            boolean hasDev = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DEVTOOLS);

            if (hasTrending) {
                LinearLayout section = verticalBox(activity);
                section.addView(toggleRow(activity, "feed trending diario", RoaSettings.TRENDING_ENABLED, onChanged));
                section.addView(cycleRow(activity, "fuente", RoaSettings.TRENDING_SOURCE, TrendingFetcher.SOURCES, onChanged));
                section.addView(cycleRow(activity, "periodo", RoaSettings.TRENDING_PERIOD, TrendingFetcher.PERIODS, onChanged));
                section.addView(cycleRow(activity, "lenguaje", RoaSettings.TRENDING_LANGUAGE, TrendingFetcher.LANGUAGES, onChanged));
                body.addView(MochaUi.framedPanel(activity, "trending & feed", section, true));
            }

            if (hasWeb) {
                LinearLayout section = verticalBox(activity);
                section.addView(toggleRow(activity, "mejorar webview interno", RoaSettings.WEB_BRIDGE_ENABLED, onChanged));
                section.addView(toggleRow(activity, "css catppuccin + system24", RoaSettings.WEB_MOCHA_CSS, onChanged));
                section.addView(toggleRow(activity, "user-agent de escritorio", RoaSettings.WEB_DESKTOP_UA, onChanged));
                body.addView(MochaUi.framedPanel(activity, "web bridge", section, false));
            }

            if (hasDock) {
                LinearLayout section = verticalBox(activity);
                section.addView(toggleRow(activity, "mostrar dock flotante [gh+]", RoaSettings.DOCK_ENABLED, onChanged));
                section.addView(toggleRow(activity, "iniciar contraído", RoaSettings.DOCK_COMPACT, onChanged));
                section.addView(cycleRow(activity, "posición", RoaSettings.DOCK_POSITION, DOCK_POSITIONS, onChanged));
                body.addView(MochaUi.framedPanel(activity, "dock tui", section, false));
            }

            if (hasDev) {
                LinearLayout section = verticalBox(activity);
                section.addView(toggleRow(activity, "activar accesos internos", RoaSettings.DEVTOOLS_ENABLED, onChanged));
                LinearLayout devRow = new LinearLayout(activity);
                devRow.setOrientation(LinearLayout.HORIZONTAL);
                TextView devBtn = MochaUi.button(activity, "developer", MochaUi.BASE, MochaUi.YELLOW, MochaUi.SURFACE0,
                        v -> GitHubNavigator.launchInternalActivity(activity, "com.github.developersettings.DeveloperSettingsActivity"));
                TextView testBtn = MochaUi.button(activity, "testing", MochaUi.BASE, MochaUi.YELLOW, MochaUi.SURFACE0,
                        v -> GitHubNavigator.launchInternalActivity(activity, "com.github.testingsettings.TestingSettingsActivity"));
                devBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                testBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                devRow.addView(devBtn);
                MochaUi.addHorizontalGap(devRow, activity, 5);
                devRow.addView(testBtn);
                section.addView(devRow);
                body.addView(MochaUi.framedPanel(activity, "developer tools", section, false));
            }

            if (!hasTrending && !hasWeb && !hasDock && !hasDev) {
                body.addView(MochaUi.framedPanel(
                        activity,
                        "status",
                        MochaUi.monoText(
                                activity,
                                "no hay parches de extensión activos en este apk.",
                                11f,
                                MochaUi.SUBTEXT0,
                                false
                        ),
                        false
                ));
            } else {
                LinearLayout quick = new LinearLayout(activity);
                quick.setOrientation(LinearLayout.HORIZONTAL);
                if (hasTrending) {
                    TextView tBtn = MochaUi.button(activity, "abrir trending", MochaUi.MAUVE_TINT, MochaUi.MAUVE, MochaUi.MAUVE,
                            v -> TrendingFeedDialog.show(activity));
                    tBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    quick.addView(tBtn);
                }
                if (hasTrending && hasWeb) {
                    MochaUi.addHorizontalGap(quick, activity, 5);
                }
                if (hasWeb) {
                    TextView wBtn = MochaUi.button(activity, "abrir web hub", MochaUi.BLUE_TINT, MochaUi.BLUE, MochaUi.BLUE,
                            v -> WebHubDialog.show(activity));
                    wBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    quick.addView(wBtn);
                }
                if (quick.getChildCount() > 0) {
                    body.addView(MochaUi.framedPanel(activity, "quick actions", quick, false));
                }
            }

            Dialog dialog = MochaUi.createMochaDialog(activity, "roa :: settings", scroll, false);
            dialog.show();
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaSettingsDialog.show failure", ex);
            if (activity != null) {
                GitHubNavigator.toast(activity, "[err] ajustes no disponibles");
            }
        }
    }

    private static LinearLayout verticalBox(Activity activity) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        return box;
    }

    private static View toggleRow(Activity activity, String label, RoaSettings.BoolPref setting, Runnable onChanged) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(MochaUi.box(MochaUi.CRUST, MochaUi.SURFACE0, 1f, activity));
        int px = MochaUi.dp(activity, 9);
        int py = MochaUi.dp(activity, 7);
        row.setPadding(px, py, px, py);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = MochaUi.dp(activity, 5);
        row.setLayoutParams(lp);
        row.setClickable(true);
        row.setFocusable(true);

        boolean initial = setting.get();
        TextView text = MochaUi.monoText(activity, label, 11f, initial ? MochaUi.TEXT : MochaUi.SUBTEXT0, false);
        text.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text);

        MochaUi.addHorizontalGap(row, activity, 8);
        TextView badge = MochaUi.toggleBadge(activity, initial);
        row.addView(badge);

        row.setOnClickListener(v -> {
            boolean next = !setting.get();
            setting.save(next);
            MochaUi.applyToggleBadgeStyle(activity, badge, next);
            text.setTextColor(next ? MochaUi.TEXT : MochaUi.SUBTEXT0);
            if (onChanged != null) {
                try {
                    onChanged.run();
                } catch (Throwable ignored) {
                }
            }
        });
        return row;
    }

    private static View cycleRow(Activity activity, String label, RoaSettings.StringPref setting, String[] values, Runnable onChanged) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(MochaUi.box(MochaUi.CRUST, MochaUi.SURFACE0, 1f, activity));
        int px = MochaUi.dp(activity, 9);
        int py = MochaUi.dp(activity, 7);
        row.setPadding(px, py, px, py);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = MochaUi.dp(activity, 5);
        row.setLayoutParams(lp);
        row.setClickable(true);
        row.setFocusable(true);

        TextView text = MochaUi.monoText(activity, label, 11f, MochaUi.SUBTEXT0, false);
        text.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text);

        TextView valBtn = MochaUi.button(activity, setting.get(), MochaUi.BASE, MochaUi.MAUVE, MochaUi.SURFACE1, null);
        valBtn.setPadding(MochaUi.dp(activity, 8), MochaUi.dp(activity, 4), MochaUi.dp(activity, 8), MochaUi.dp(activity, 4));
        View.OnClickListener cycle = v -> {
            String next = RoaSettings.nextValue(setting.get(), values);
            setting.save(next);
            valBtn.setText(next);
            if (onChanged != null) {
                try {
                    onChanged.run();
                } catch (Throwable ignored) {
                }
            }
        };
        valBtn.setOnClickListener(cycle);
        row.setOnClickListener(cycle);
        row.addView(valBtn);
        return row;
    }

    private RoaSettingsDialog() {
    }
}
