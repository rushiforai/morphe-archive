package app.patchlab.youtube.downloads;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.patchlab.settings.PatchLabIcons;
import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.player.AdvancedPlayerController;

/**
 * PatchLab Native Download Manager Panel & Draggable Floating Quick-Access Pill.
 *
 * - Provides a dedicated interactive panel to manage all active, paused, completed, and failed
 *   downloads with live MB/s throughput, ETA, Pause/Resume/Cancel, Retry, Open, Share & Delete.
 * - Attaches a lightweight, draggable floating progress pill directly inside the active Activity's
 *   content frame (zero overlay permission needed) during downloads or permanently when pinned.
 */
public final class DownloadManagerPanel {
    private static final String TAG = "PatchLab-DlPanel";
    private static final String PILL_TAG = "patchlab_dl_floating_pill";

    private static final int TAB_ALL = 0;
    private static final int TAB_ACTIVE = 1;
    private static final int TAB_COMPLETED = 2;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<Activity> trackedActivityRef = new WeakReference<Activity>(null);
    private static WeakReference<PanelInstance> activePanelRef = new WeakReference<PanelInstance>(null);

    // Remember dragged pill position across activity resumes in session (-1 = default bottom-right)
    private static float savedPillX = -1f;
    private static float savedPillY = -1f;

    private static final Runnable PILL_REFRESH_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            refreshFloatingPillOnMain();
        }
    };

    private static final class Palette {
        final int surface;
        final int cardBg;
        final int chipBg;
        final int text;
        final int muted;
        final int accent;
        final int line;
        final int ok;
        final int warn;
        final int err;
        final int pillBg;

        Palette(Context ctx) {
            boolean light = isLightTheme(ctx);
            boolean amoled = !light && PatchLabPrefs.isAmoledTheme();
            if (light) {
                surface = 0xFFFFFFFF;
                cardBg = 0xFFF3F6FC;
                chipBg = 0xFFE8EDF5;
                text = 0xFF1F1F1F;
                muted = 0xFF5F6368;
                int custom = PatchLabPrefs.getAccentColor();
                accent = (custom != 0xFFA8C7FA && custom != 0) ? custom : 0xFF1A73E8;
                line = 0xFFE0E0E0;
                ok = 0xFF1E8E3E;
                warn = 0xFFE37400;
                err = 0xFFD93025;
                pillBg = 0xF2FFFFFF;
            } else if (amoled) {
                surface = 0xFF000000;
                cardBg = 0xFF11141A;
                chipBg = 0xFF1B202A;
                text = 0xFFF1F1F1;
                muted = 0xFFA8A8A8;
                accent = PatchLabPrefs.getAccentColor();
                line = 0xFF222222;
                ok = 0xFF6DD58C;
                warn = 0xFFF5B971;
                err = 0xFFFF6B63;
                pillBg = 0xEB0A0D12;
            } else {
                surface = 0xFF1D1D1D;
                cardBg = 0xFF252930;
                chipBg = 0xFF303540;
                text = 0xFFF1F1F1;
                muted = 0xFFB3B3B3;
                accent = PatchLabPrefs.getAccentColor();
                line = 0xFF343434;
                ok = 0xFF6DD58C;
                warn = 0xFFF5B971;
                err = 0xFFFF6B63;
                pillBg = 0xEB22262E;
            }
        }
    }

    private DownloadManagerPanel() {}

    // ---- Lifecycle & External Triggers ----

    public static void onActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        trackedActivityRef = new WeakReference<Activity>(activity);
        MAIN.post(PILL_REFRESH_RUNNABLE);
    }

    public static void onTasksChanged() {
        MAIN.removeCallbacks(PILL_REFRESH_RUNNABLE);
        MAIN.post(PILL_REFRESH_RUNNABLE);
    }

    public static void refreshFloatingPill() {
        MAIN.removeCallbacks(PILL_REFRESH_RUNNABLE);
        MAIN.post(PILL_REFRESH_RUNNABLE);
    }

    // ---- Full Download Manager Panel Dialog ----

    public static void show(final Context ctx) {
        if (ctx == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    PanelInstance prev = activePanelRef.get();
                    if (prev != null && prev.isShowing()) {
                        prev.refreshNow(true);
                        return;
                    }
                    Activity act = (ctx instanceof Activity)
                            ? (Activity) ctx : AdvancedPlayerController.getActiveActivity();
                    Context hostCtx = (act != null && !act.isFinishing() && !act.isDestroyed()) ? act : ctx;
                    PanelInstance inst = new PanelInstance(hostCtx, act);
                    activePanelRef = new WeakReference<PanelInstance>(inst);
                    inst.show();
                } catch (Throwable t) {
                    Log.w(TAG, "show panel failed: " + t.getMessage());
                }
            }
        });
    }

    private static final class CardHolder {
        final ProgressBar progressBar;
        final TextView statsLeft;
        final TextView statsRight;

        CardHolder(ProgressBar pb, TextView left, TextView right) {
            this.progressBar = pb;
            this.statsLeft = left;
            this.statsRight = right;
        }
    }

    private static final class PanelInstance {
        final Context ctx;
        final Activity hostActivity;
        final Palette pal;
        final Dialog dialog;

        final TextView summaryTv;
        final TextView speedBtn;
        final TextView tabAll;
        final TextView tabActive;
        final TextView tabCompleted;
        final LinearLayout listHost;
        final TextView clearBtn;

        int selectedTab = TAB_ALL;
        String lastStructureSignature = "";
        final Map<String, CardHolder> cardHolders = new HashMap<String, CardHolder>();
        boolean dismissed = false;

        final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                if (dismissed || !dialog.isShowing()) return;
                refreshNow(false);
                MAIN.postDelayed(this, 400L);
            }
        };

        PanelInstance(Context ctx, Activity hostActivity) {
            this.ctx = ctx;
            this.hostActivity = hostActivity;
            this.pal = new Palette(ctx);
            this.dialog = new Dialog(ctx);
            this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable rootBg = new GradientDrawable();
            rootBg.setColor(pal.surface);
            rootBg.setCornerRadius(dp(ctx, 20));
            rootBg.setStroke(dp(ctx, 1), pal.line);
            root.setBackground(rootBg);

            // ---- Header ----
            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(LinearLayout.VERTICAL);
            header.setPadding(dp(ctx, 18), dp(ctx, 16), dp(ctx, 18), dp(ctx, 10));

            LinearLayout topRow = new LinearLayout(ctx);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            ImageView hdrIc = new ImageView(ctx);
            hdrIc.setImageDrawable(PatchLabIcons.create(ctx, "download", pal.accent, 22));
            LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(ctx, 22), dp(ctx, 22));
            icLp.rightMargin = dp(ctx, 10);
            topRow.addView(hdrIc, icLp);

            TextView titleTv = new TextView(ctx);
            titleTv.setText(PatchLabPrefs.tr("Administrador de descargas"));
            titleTv.setTextColor(pal.text);
            titleTv.setTextSize(17.5f);
            titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titleTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            topRow.addView(titleTv);

            speedBtn = makePillButton(ctx, PatchLabPrefs.getDownloadsParallelThreads() + "x ▾",
                    pal.chipBg, pal.accent, pal.accent);
            speedBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSpeedModePicker(ctx, new Runnable() {
                        @Override
                        public void run() {
                            speedBtn.setText(PatchLabPrefs.getDownloadsParallelThreads() + "x ▾");
                            refreshNow(true);
                        }
                    });
                }
            });
            topRow.addView(speedBtn);
            header.addView(topRow);

            // Summary + Quick "+ Current Video" button row
            LinearLayout subRow = new LinearLayout(ctx);
            subRow.setOrientation(LinearLayout.HORIZONTAL);
            subRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = dp(ctx, 6);
            subRow.setLayoutParams(subLp);

            summaryTv = new TextView(ctx);
            summaryTv.setTextColor(pal.muted);
            summaryTv.setTextSize(12.5f);
            summaryTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            subRow.addView(summaryTv);

            String activeVid = AdvancedPlayerController.getActiveVideoId();
            if (activeVid != null && !activeVid.isEmpty()) {
                TextView addCurBtn = makePillButton(ctx, PatchLabPrefs.tr("+ Video actual"),
                        pal.chipBg, pal.accent, 0);
                addCurBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Activity act = hostActivity != null ? hostActivity : AdvancedPlayerController.getActiveActivity();
                        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                            dialog.dismiss();
                            DownloadsEngine.showForCurrentVideo(act);
                        }
                    }
                });
                subRow.addView(addCurBtn);
            }
            header.addView(subRow);

            // ---- Filter Tabs ----
            LinearLayout tabsRow = new LinearLayout(ctx);
            tabsRow.setOrientation(LinearLayout.HORIZONTAL);
            tabsRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = dp(ctx, 10);
            tabsRow.setLayoutParams(tlp);

            tabAll = makeTabChip(ctx, TAB_ALL);
            tabActive = makeTabChip(ctx, TAB_ACTIVE);
            tabCompleted = makeTabChip(ctx, TAB_COMPLETED);
            tabsRow.addView(tabAll, makeTabLp(ctx, true));
            tabsRow.addView(tabActive, makeTabLp(ctx, true));
            tabsRow.addView(tabCompleted, makeTabLp(ctx, false));
            header.addView(tabsRow);

            root.addView(header);

            View topLine = new View(ctx);
            topLine.setBackgroundColor(pal.line);
            root.addView(topLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1)));

            // ---- Scrollable Tasks List ----
            ScrollView scroll = new ScrollView(ctx);
            scroll.setVerticalScrollBarEnabled(true);
            listHost = new LinearLayout(ctx);
            listHost.setOrientation(LinearLayout.VERTICAL);
            listHost.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
            scroll.addView(listHost);
            root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // ---- Footer ----
            View botLine = new View(ctx);
            botLine.setBackgroundColor(pal.line);
            root.addView(botLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1)));

            LinearLayout footer = new LinearLayout(ctx);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.CENTER_VERTICAL);
            footer.setPadding(dp(ctx, 16), dp(ctx, 8), dp(ctx, 16), dp(ctx, 10));

            TextView dirTv = new TextView(ctx);
            dirTv.setText("Download/PatchLab");
            dirTv.setTextColor(pal.muted);
            dirTv.setTextSize(11.5f);
            dirTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            footer.addView(dirTv);

            clearBtn = new TextView(ctx);
            clearBtn.setText(PatchLabPrefs.tr("Limpiar"));
            clearBtn.setTextColor(pal.muted);
            clearBtn.setTextSize(13.5f);
            clearBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            clearBtn.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
            clearBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DownloadsEngine.clearFinishedHistory();
                    refreshNow(true);
                }
            });
            footer.addView(clearBtn);

            TextView closeBtn = new TextView(ctx);
            closeBtn.setText(PatchLabPrefs.tr("CERRAR"));
            closeBtn.setTextColor(pal.accent);
            closeBtn.setTextSize(14f);
            closeBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            closeBtn.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { dialog.dismiss(); }
            });
            footer.addView(closeBtn);
            root.addView(footer);

            dialog.setContentView(root);
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface d) {
                    dismissed = true;
                    MAIN.removeCallbacks(ticker);
                }
            });
        }

        private LinearLayout.LayoutParams makeTabLp(Context ctx, boolean rightMargin) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (rightMargin) lp.rightMargin = dp(ctx, 6);
            return lp;
        }

        private TextView makeTabChip(Context ctx, final int tabIndex) {
            TextView tv = new TextView(ctx);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(12.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setPadding(dp(ctx, 8), dp(ctx, 7), dp(ctx, 8), dp(ctx, 7));
            tv.setSingleLine(true);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selectedTab != tabIndex) {
                        selectedTab = tabIndex;
                        refreshNow(true);
                    }
                }
            });
            return tv;
        }

        boolean isShowing() {
            return !dismissed && dialog.isShowing();
        }

        void show() {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
                int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
                int dlgW = Math.min(screenW - dp(ctx, 22), dp(ctx, 500));
                int dlgH = (int) (screenH * 0.80f);
                dialog.getWindow().setLayout(dlgW, dlgH);
            }
            refreshNow(true);
            dialog.show();
            MAIN.removeCallbacks(ticker);
            MAIN.postDelayed(ticker, 400L);
        }

        void refreshNow(boolean forceRebuild) {
            if (dismissed) return;
            List<DownloadsEngine.DownloadTask> all = DownloadsEngine.getAllTasksSnapshot();
            int activeAndPaused = 0;
            int completedCount = 0;
            int finishableCount = 0;
            for (DownloadsEngine.DownloadTask t : all) {
                if (t.isActive() || t.isPaused()) activeAndPaused++;
                if (t.state == DownloadsEngine.STATE_COMPLETED) completedCount++;
                if (t.state == DownloadsEngine.STATE_COMPLETED
                        || t.state == DownloadsEngine.STATE_FAILED
                        || t.state == DownloadsEngine.STATE_CANCELLED) {
                    finishableCount++;
                }
            }

            summaryTv.setText(DownloadsEngine.getManagerSummaryText());
            clearBtn.setVisibility(finishableCount > 0 ? View.VISIBLE : View.GONE);

            styleTab(tabAll, selectedTab == TAB_ALL,
                    PatchLabPrefs.tr("Todas") + " (" + all.size() + ")");
            styleTab(tabActive, selectedTab == TAB_ACTIVE,
                    PatchLabPrefs.tr("Activas") + " (" + activeAndPaused + ")");
            styleTab(tabCompleted, selectedTab == TAB_COMPLETED,
                    PatchLabPrefs.tr("Completadas") + " (" + completedCount + ")");

            List<DownloadsEngine.DownloadTask> visible = new ArrayList<DownloadsEngine.DownloadTask>();
            for (DownloadsEngine.DownloadTask t : all) {
                if (selectedTab == TAB_ACTIVE && !(t.isActive() || t.isPaused())) continue;
                if (selectedTab == TAB_COMPLETED && t.state != DownloadsEngine.STATE_COMPLETED) continue;
                visible.add(t);
            }

            StringBuilder sig = new StringBuilder();
            sig.append(selectedTab).append(':');
            for (DownloadsEngine.DownloadTask t : visible) {
                sig.append(t.id).append('#').append(t.state).append(';');
            }
            String newSig = sig.toString();

            if (forceRebuild || !newSig.equals(lastStructureSignature)) {
                lastStructureSignature = newSig;
                rebuildTaskViews(visible);
            } else {
                // Smooth in-place progress/speed/ETA update so clicks on buttons never drop
                for (DownloadsEngine.DownloadTask t : visible) {
                    CardHolder h = cardHolders.get(t.id);
                    if (h != null) updateActiveCardTexts(t, h);
                }
            }
        }

        private void styleTab(TextView tv, boolean active, String label) {
            tv.setText(label);
            GradientDrawable gd = new GradientDrawable();
            gd.setCornerRadius(dp(ctx, 10));
            if (active) {
                gd.setColor(pal.cardBg);
                gd.setStroke(dp(ctx, 1), pal.accent);
                tv.setTextColor(pal.accent);
            } else {
                gd.setColor(pal.chipBg);
                tv.setTextColor(pal.muted);
            }
            tv.setBackground(gd);
        }

        private void rebuildTaskViews(List<DownloadsEngine.DownloadTask> visible) {
            listHost.removeAllViews();
            cardHolders.clear();

            if (visible.isEmpty()) {
                LinearLayout emptyBox = new LinearLayout(ctx);
                emptyBox.setOrientation(LinearLayout.VERTICAL);
                emptyBox.setGravity(Gravity.CENTER_HORIZONTAL);
                emptyBox.setPadding(dp(ctx, 20), dp(ctx, 42), dp(ctx, 20), dp(ctx, 42));

                ImageView ic = new ImageView(ctx);
                ic.setImageDrawable(PatchLabIcons.create(ctx, "download", pal.muted, 40));
                emptyBox.addView(ic, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));

                TextView t1 = new TextView(ctx);
                t1.setText(PatchLabPrefs.tr("No hay descargas todavía."));
                t1.setTextColor(pal.text);
                t1.setTextSize(15f);
                t1.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                t1.setPadding(0, dp(ctx, 12), 0, dp(ctx, 4));
                emptyBox.addView(t1);

                TextView t2 = new TextView(ctx);
                t2.setText(PatchLabPrefs.tr("Toca Descargar en cualquier video para empezar."));
                t2.setTextColor(pal.muted);
                t2.setTextSize(13f);
                t2.setGravity(Gravity.CENTER);
                emptyBox.addView(t2);

                listHost.addView(emptyBox);
                return;
            }

            for (DownloadsEngine.DownloadTask t : visible) {
                listHost.addView(buildTaskCard(t));
            }
        }

        private View buildTaskCard(final DownloadsEngine.DownloadTask t) {
            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(pal.cardBg);
            bg.setCornerRadius(dp(ctx, 14));
            if (t.state == DownloadsEngine.STATE_DOWNLOADING || t.state == DownloadsEngine.STATE_MUXING) {
                bg.setStroke(dp(ctx, 1), pal.accent);
            }
            card.setBackground(bg);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(ctx, 9);
            card.setLayoutParams(clp);

            // Title
            TextView titleTv = new TextView(ctx);
            titleTv.setText(!TextUtils.isEmpty(t.title) ? t.title : t.fileName);
            titleTv.setTextColor(pal.text);
            titleTv.setTextSize(14.5f);
            titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titleTv.setMaxLines(2);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(titleTv);

            // Subtitle (quality · container · threads)
            TextView metaTv = new TextView(ctx);
            StringBuilder meta = new StringBuilder();
            if (!TextUtils.isEmpty(t.qualityLabel)) meta.append(t.qualityLabel);
            if (!TextUtils.isEmpty(t.outExtension)) {
                if (meta.length() > 0) meta.append(" · ");
                meta.append(t.outExtension.replace(".", "").toUpperCase(Locale.US));
            }
            if (t.parallelThreads > 1) {
                meta.append(" · ").append(t.parallelThreads).append("x");
            }
            metaTv.setText(meta.toString());
            metaTv.setTextColor(pal.muted);
            metaTv.setTextSize(12f);
            metaTv.setPadding(0, dp(ctx, 2), 0, dp(ctx, 6));
            card.addView(metaTv);

            if (t.isActive() || t.isPaused()) {
                ProgressBar pb = new ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal);
                pb.setMax(1000);
                pb.setProgressDrawable(makeProgressDrawable(ctx, pal.chipBg,
                        t.isPaused() ? pal.warn : pal.accent));
                LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 6));
                pblp.bottomMargin = dp(ctx, 6);
                card.addView(pb, pblp);

                LinearLayout statsRow = new LinearLayout(ctx);
                statsRow.setOrientation(LinearLayout.HORIZONTAL);
                statsRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView leftTv = new TextView(ctx);
                leftTv.setTextColor(pal.text);
                leftTv.setTextSize(12f);
                leftTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                statsRow.addView(leftTv);

                TextView rightTv = new TextView(ctx);
                rightTv.setTextColor(t.isPaused() ? pal.warn : pal.accent);
                rightTv.setTextSize(12f);
                rightTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                statsRow.addView(rightTv);
                card.addView(statsRow);

                CardHolder holder = new CardHolder(pb, leftTv, rightTv);
                cardHolders.put(t.id, holder);
                updateActiveCardTexts(t, holder);

                if (t.state != DownloadsEngine.STATE_MUXING) {
                    LinearLayout actions = makeActionRow(ctx);
                    if (t.isPaused()) {
                        actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Reanudar"), pal.chipBg, pal.accent,
                                new View.OnClickListener() {
                                    @Override public void onClick(View v) {
                                        DownloadsEngine.resumeDownload(t.id);
                                        refreshNow(true);
                                    }
                                }));
                    } else {
                        actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Pausar"), pal.chipBg, pal.text,
                                new View.OnClickListener() {
                                    @Override public void onClick(View v) {
                                        DownloadsEngine.pauseDownload(t.id);
                                        refreshNow(true);
                                    }
                                }));
                    }
                    actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Cancelar"), pal.chipBg, pal.err,
                            new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    DownloadsEngine.cancelDownload(t.id);
                                    refreshNow(true);
                                }
                            }));
                    card.addView(actions);
                }
            } else if (t.state == DownloadsEngine.STATE_COMPLETED) {
                TextView statusTv = new TextView(ctx);
                StringBuilder sb = new StringBuilder(PatchLabPrefs.tr("Completado"));
                if (t.totalBytes > 0L) sb.append(" · ").append(DownloadsEngine.formatSize(t.totalBytes));
                if (t.avgSpeedBytesPerSec > 0L) {
                    sb.append(" · ").append(DownloadsEngine.formatSpeed(t.avgSpeedBytesPerSec));
                }
                statusTv.setText(sb.toString());
                statusTv.setTextColor(pal.ok);
                statusTv.setTextSize(12.5f);
                statusTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                card.addView(statusTv);

                LinearLayout actions = makeActionRow(ctx);
                actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Abrir"), pal.chipBg, pal.accent,
                        new View.OnClickListener() {
                            @Override public void onClick(View v) { openDownloadedMedia(ctx, t); }
                        }));
                actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Compartir"), pal.chipBg, pal.text,
                        new View.OnClickListener() {
                            @Override public void onClick(View v) { shareDownloadedMedia(ctx, t); }
                        }));
                actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Eliminar"), pal.chipBg, pal.err,
                        new View.OnClickListener() {
                            @Override public void onClick(View v) { confirmDeleteTask(t); }
                        }));
                card.addView(actions);
            } else {
                TextView statusTv = new TextView(ctx);
                String label = (t.state == DownloadsEngine.STATE_CANCELLED)
                        ? PatchLabPrefs.tr("Cancelado")
                        : (PatchLabPrefs.tr("Error") + (TextUtils.isEmpty(t.errorMessage) ? "" : (": " + t.errorMessage)));
                statusTv.setText(label);
                statusTv.setTextColor(t.state == DownloadsEngine.STATE_CANCELLED ? pal.muted : pal.err);
                statusTv.setTextSize(12.5f);
                card.addView(statusTv);

                LinearLayout actions = makeActionRow(ctx);
                actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Reintentar"), pal.chipBg, pal.accent,
                        new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                DownloadsEngine.retryDownload(t.id);
                                refreshNow(true);
                            }
                        }));
                actions.addView(makeActionBtn(ctx, PatchLabPrefs.tr("Eliminar"), pal.chipBg, pal.muted,
                        new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                DownloadsEngine.removeTask(t.id, false);
                                refreshNow(true);
                            }
                        }));
                card.addView(actions);
            }

            return card;
        }

        private void updateActiveCardTexts(DownloadsEngine.DownloadTask t, CardHolder h) {
            if (t.state == DownloadsEngine.STATE_MUXING) {
                h.progressBar.setIndeterminate(true);
                h.statsLeft.setText(DownloadsEngine.formatSize(t.getDownloadedBytes()));
                h.statsRight.setText(PatchLabPrefs.tr("Combinando video y audio…"));
                return;
            }
            if (t.state == DownloadsEngine.STATE_QUEUED) {
                h.progressBar.setIndeterminate(true);
                h.statsLeft.setText(PatchLabPrefs.tr("En cola…"));
                h.statsRight.setText(t.parallelThreads + "x");
                return;
            }
            long done = t.getDownloadedBytes();
            long tot = t.totalBytes;
            if (tot > 0L) {
                h.progressBar.setIndeterminate(false);
                int permille = (int) Math.min(1000L, (done * 1000L) / tot);
                h.progressBar.setProgress(permille);
                int pct = t.getProgressPercent();
                h.statsLeft.setText(pct + "% · " + DownloadsEngine.formatSize(done)
                        + " / " + DownloadsEngine.formatSize(tot));
            } else {
                h.progressBar.setIndeterminate(t.state == DownloadsEngine.STATE_DOWNLOADING);
                h.statsLeft.setText(DownloadsEngine.formatSize(done));
            }
            if (t.state == DownloadsEngine.STATE_PAUSED) {
                h.statsRight.setText(PatchLabPrefs.tr("Pausado"));
            } else {
                StringBuilder r = new StringBuilder();
                if (t.speedBytesPerSec > 0L) {
                    r.append(DownloadsEngine.formatSpeed(t.speedBytesPerSec));
                    if (t.etaSeconds > 0L) r.append(" · ").append(DownloadsEngine.formatEta(t.etaSeconds));
                } else {
                    r.append(PatchLabPrefs.tr("Descargando…"));
                }
                h.statsRight.setText(r.toString());
            }
        }

        private void confirmDeleteTask(final DownloadsEngine.DownloadTask t) {
            new AlertDialog.Builder(ctx)
                    .setTitle(PatchLabPrefs.tr("Eliminar"))
                    .setMessage(t.fileName)
                    .setPositiveButton(PatchLabPrefs.tr("Solo del historial", "History only"), new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) {
                            DownloadsEngine.removeTask(t.id, false);
                            refreshNow(true);
                        }
                    })
                    .setNeutralButton(PatchLabPrefs.tr("Borrar archivo", "Delete file"), new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) {
                            DownloadsEngine.removeTask(t.id, true);
                            refreshNow(true);
                        }
                    })
                    .setNegativeButton(PatchLabPrefs.tr("Cancelar"), null)
                    .show();
        }
    }

    // ---- Draggable Floating Quick-Access Pill ----

    private static void refreshFloatingPillOnMain() {
        // Also poke open panel if visible
        PanelInstance panel = activePanelRef.get();
        if (panel != null && panel.isShowing()) {
            panel.refreshNow(false);
        }

        Activity act = trackedActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            act = AdvancedPlayerController.getActiveActivity();
        }
        if (act == null || act.isFinishing() || act.isDestroyed()) return;

        ViewGroup content = act.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) content;

        boolean enabled = PatchLabPrefs.isDownloadsEnabled();
        boolean pinned = PatchLabPrefs.isDownloadsPanelPinned();
        boolean floating = PatchLabPrefs.isDownloadsFloatingPanel();
        int active = DownloadsEngine.getActiveCount();
        int paused = DownloadsEngine.getPausedCount();
        boolean recentDone = DownloadsEngine.hasRecentlyCompleted();

        boolean shouldShow = enabled && (pinned || (floating && (active > 0 || paused > 0 || recentDone)));
        View existing = root.findViewWithTag(PILL_TAG);

        if (!shouldShow) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }

        if (existing == null) {
            existing = createFloatingPill(act, root);
            root.addView(existing);
        }
        updateFloatingPillVisuals(act, existing, active, paused, recentDone);

        // Schedule auto-hide check after the 4.5s "✓ Listo" banner finishes
        if (active == 0 && paused == 0 && recentDone && !pinned) {
            MAIN.removeCallbacks(PILL_REFRESH_RUNNABLE);
            MAIN.postDelayed(PILL_REFRESH_RUNNABLE, 4700L);
        }
    }

    private static View createFloatingPill(final Activity act, final FrameLayout root) {
        final Palette pal = new Palette(act);
        final LinearLayout wrapper = new LinearLayout(act);
        wrapper.setTag(PILL_TAG);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setElevation(dp(act, 8));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(pal.pillBg);
        bg.setCornerRadius(dp(act, 22));
        bg.setStroke(dp(act, 1), pal.accent);
        wrapper.setBackground(bg);

        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(act, 12), dp(act, 8), dp(act, 14), dp(act, 7));

        ImageView ic = new ImageView(act);
        ic.setImageDrawable(PatchLabIcons.create(act, "download", pal.accent, 18));
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(act, 18), dp(act, 18));
        icLp.rightMargin = dp(act, 7);
        row.addView(ic, icLp);

        TextView label = new TextView(act);
        label.setId(android.R.id.text1);
        label.setTextColor(pal.text);
        label.setTextSize(12.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setSingleLine(true);
        row.addView(label);
        wrapper.addView(row);

        // Slim bottom progress strip inside pill
        ProgressBar miniPb = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        miniPb.setId(android.R.id.progress);
        miniPb.setMax(100);
        miniPb.setProgressDrawable(makeProgressDrawable(act, 0x33FFFFFF, pal.accent));
        LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 3));
        pblp.leftMargin = dp(act, 14);
        pblp.rightMargin = dp(act, 14);
        pblp.bottomMargin = dp(act, 3);
        wrapper.addView(miniPb, pblp);

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (savedPillX >= 0f && savedPillY >= 0f) {
            flp.gravity = Gravity.TOP | Gravity.START;
            wrapper.setX(savedPillX);
            wrapper.setY(savedPillY);
        } else {
            flp.gravity = Gravity.BOTTOM | Gravity.END;
            flp.bottomMargin = dp(act, 92);
            flp.rightMargin = dp(act, 14);
        }
        wrapper.setLayoutParams(flp);

        // Drag-or-tap touch handler
        final int touchSlop = ViewConfiguration.get(act).getScaledTouchSlop();
        wrapper.setOnTouchListener(new View.OnTouchListener() {
            float downRawX, downRawY;
            float startX, startY;
            boolean dragging;

            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        startX = v.getX();
                        startY = v.getY();
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = ev.getRawX() - downRawX;
                        float dy = ev.getRawY() - downRawY;
                        if (!dragging && (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop)) {
                            dragging = true;
                        }
                        if (dragging) {
                            float maxX = Math.max(0f, root.getWidth() - v.getWidth());
                            float maxY = Math.max(0f, root.getHeight() - v.getHeight());
                            float nx = Math.max(0f, Math.min(maxX, startX + dx));
                            float ny = Math.max(dp(act, 28), Math.min(maxY, startY + dy));
                            v.setX(nx);
                            v.setY(ny);
                            savedPillX = nx;
                            savedPillY = ny;
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!dragging) {
                            show(act);
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });

        return wrapper;
    }

    private static void updateFloatingPillVisuals(Context ctx, View pill, int active, int paused, boolean recentDone) {
        TextView label = pill.findViewById(android.R.id.text1);
        ProgressBar miniPb = pill.findViewById(android.R.id.progress);
        if (label == null || miniPb == null) return;

        if (active > 0) {
            int pct = DownloadsEngine.getAggregateProgressPercent();
            long bps = DownloadsEngine.getAggregateSpeedBps();
            StringBuilder sb = new StringBuilder();
            if (active > 1) sb.append(active).append(" · ");
            if (pct >= 0) {
                sb.append(pct).append("%");
                miniPb.setVisibility(View.VISIBLE);
                miniPb.setIndeterminate(false);
                miniPb.setProgress(pct);
            } else {
                sb.append("Mux…");
                miniPb.setVisibility(View.VISIBLE);
                miniPb.setIndeterminate(true);
            }
            if (bps > 0L) {
                sb.append(" · ").append(DownloadsEngine.formatSpeed(bps));
            }
            label.setText(sb.toString());
        } else if (paused > 0) {
            label.setText(PatchLabPrefs.tr("Pausado") + " (" + paused + ")");
            miniPb.setVisibility(View.GONE);
        } else if (recentDone) {
            label.setText("✓ " + PatchLabPrefs.tr("Completado"));
            miniPb.setVisibility(View.VISIBLE);
            miniPb.setIndeterminate(false);
            miniPb.setProgress(100);
        } else {
            int comp = DownloadsEngine.getCompletedCount();
            label.setText(PatchLabPrefs.tr("Descargas") + (comp > 0 ? (" (" + comp + ")") : ""));
            miniPb.setVisibility(View.GONE);
        }
    }

    // ---- Shared Helper Dialogs & Intents ----

    public static void showSpeedModePicker(final Context ctx, final Runnable onChanged) {
        final String[] labels = new String[]{
                "1x " + PatchLabPrefs.tr("Ahorro") + PatchLabPrefs.tr(" (1 conexión)", " (1 connection)"),
                "2x " + PatchLabPrefs.tr("Estándar") + PatchLabPrefs.tr(" (2 conexiones)", " (2 connections)"),
                "4x " + PatchLabPrefs.tr("Turbo (recomendado)") + PatchLabPrefs.tr(" (4 conexiones)", " (4 connections)"),
                "6x " + PatchLabPrefs.tr("Ultra rápido") + PatchLabPrefs.tr(" (6 conexiones)", " (6 connections)"),
        };
        final int[] vals = new int[]{1, 2, 4, 6};
        int cur = PatchLabPrefs.getDownloadsParallelThreads();
        int checked = 2;
        for (int i = 0; i < vals.length; i++) {
            if (vals[i] == cur) { checked = i; break; }
        }
        new AlertDialog.Builder(ctx)
                .setTitle(PatchLabPrefs.tr("Velocidad de descarga (conexiones)"))
                .setSingleChoiceItems(labels, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        PatchLabPrefs.setDownloadsParallelThreads(vals[which]);
                        d.dismiss();
                        if (onChanged != null) onChanged.run();
                    }
                })
                .setNegativeButton(PatchLabPrefs.tr("Cancelar"), null)
                .show();
    }

    private static void openDownloadedMedia(Context ctx, DownloadsEngine.DownloadTask t) {
        try {
            if (TextUtils.isEmpty(t.contentUri)) {
                Toast.makeText(ctx, PatchLabPrefs.tr("Archivo guardado en Download/PatchLab/",
                        "File saved in Download/PatchLab/") + t.fileName, Toast.LENGTH_LONG).show();
                return;
            }
            Uri uri = Uri.parse(t.contentUri);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, !TextUtils.isEmpty(t.outMime) ? t.outMime : "video/mp4");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable e) {
            Toast.makeText(ctx, PatchLabPrefs.tr("Guardado en Download/PatchLab/",
                    "Saved in Download/PatchLab/") + t.fileName, Toast.LENGTH_LONG).show();
        }
    }

    private static void shareDownloadedMedia(Context ctx, DownloadsEngine.DownloadTask t) {
        try {
            if (TextUtils.isEmpty(t.contentUri)) {
                Toast.makeText(ctx, PatchLabPrefs.tr("Archivo en Download/PatchLab/",
                        "File in Download/PatchLab/") + t.fileName, Toast.LENGTH_SHORT).show();
                return;
            }
            Uri uri = Uri.parse(t.contentUri);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType(!TextUtils.isEmpty(t.outMime) ? t.outMime : "video/*");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(share, t.fileName);
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(chooser);
        } catch (Throwable e) {
            Toast.makeText(ctx, PatchLabPrefs.tr("No se pudo compartir: ",
                    "Could not share: ") + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // ---- View Builders ----

    private static LinearLayout makeActionRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 8);
        row.setLayoutParams(lp);
        return row;
    }

    private static TextView makeActionBtn(Context ctx, String text, int bgColor, int fgColor,
                                          View.OnClickListener onClick) {
        TextView btn = makePillButton(ctx, text, bgColor, fgColor, 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(ctx, 8);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(onClick);
        return btn;
    }

    private static TextView makePillButton(Context ctx, String text, int bgColor, int fgColor, int strokeColor) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fgColor);
        tv.setTextSize(12.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setPadding(dp(ctx, 11), dp(ctx, 6), dp(ctx, 11), dp(ctx, 6));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(ctx, 10));
        if (strokeColor != 0) gd.setStroke(dp(ctx, 1), strokeColor);
        tv.setBackground(gd);
        return tv;
    }

    private static Drawable makeProgressDrawable(Context ctx, int trackColor, int fillColor) {
        float r = dp(ctx, 4);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(trackColor);
        bg.setCornerRadius(r);

        GradientDrawable fill = new GradientDrawable();
        fill.setColor(fillColor);
        fill.setCornerRadius(r);
        ClipDrawable clip = new ClipDrawable(fill, Gravity.START, ClipDrawable.HORIZONTAL);

        LayerDrawable ld = new LayerDrawable(new Drawable[]{bg, clip});
        ld.setId(0, android.R.id.background);
        ld.setId(1, android.R.id.progress);
        return ld;
    }

    private static boolean isLightTheme(Context ctx) {
        String mode = PatchLabPrefs.getThemeMode();
        if ("light".equals(mode)) return true;
        if ("dark".equals(mode) || "amoled".equals(mode) || PatchLabPrefs.isAmoledTheme()) return false;
        int ui = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return ui != Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}