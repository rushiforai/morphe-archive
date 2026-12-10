package app.template.extension.zalo.update;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

public final class ZenUpdatePanel {
    private ZenUpdatePanel() {}

    public static void addTo(LinearLayout list, Context context, boolean dark, boolean vi) {
        addTo(list, context, dark, vi, null);
    }

    public static void addTo(LinearLayout list, Context context, boolean dark, boolean vi, Runnable onUpToDate) {
        var prefs = ZenPrefs.of(context);
        float d = context.getResources().getDisplayMetrics().density;

        View check = ZaloUi.row(context, vi ? "Kiểm tra ngay" : "Check now",
            ZaloUi.zdsIcon(context, "info_circle", dark), false, dark, null);

        LinearLayout updateContainer = new LinearLayout(context);
        updateContainer.setOrientation(LinearLayout.VERTICAL);
        updateContainer.setPadding(Math.round(16 * d), Math.round(8 * d), Math.round(16 * d), Math.round(16 * d));

        TextView statusText = new TextView(context);
        statusText.setTextColor(ZaloUi.secondaryText(dark));
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        statusText.setLineSpacing(0f, 1.3f);
        updateContainer.addView(statusText, new LinearLayout.LayoutParams(-1, -2));

        // Shared controller for 3 download buttons + gorgeous progress bar + Q&A
        UpdateActionBlock block = new UpdateActionBlock(context, dark, vi);
        LinearLayout.LayoutParams blockLp = new LinearLayout.LayoutParams(-1, -2);
        blockLp.topMargin = Math.round(10 * d);
        updateContainer.addView(block.root, blockLp);

        View[] betaRowRef = {null};
        int[] generation = {0};

        block.onBusyChanged = busy -> {
            check.setEnabled(!busy);
            check.setAlpha(busy ? 0.45f : 1f);
            setRowInteractive(betaRowRef[0], !busy);
        };
        block.onMessage = msg -> statusText.setText(msg);

        Runnable refresh = () -> {
            int request = ++generation[0];
            block.bindRelease(null, request);
            check.setEnabled(false);
            check.setAlpha(0.55f);
            statusText.setText(vi ? "Đang kiểm tra bản cập nhật mới…" : "Checking for updates…");
            ZenReleaseCheck.check(context, true, (release, success) -> {
                if (generation[0] != request) return;
                check.setEnabled(true);
                check.setAlpha(1f);
                block.bindRelease(release, request);
                if (release != null) {
                    statusText.setText(formatReleaseHeader(release, vi));
                } else if (success) {
                    statusText.setText(vi ? "Bạn đang dùng bản Zen mới nhất." : "You are on the latest version.");
                    if (onUpToDate != null) onUpToDate.run();
                } else {
                    statusText.setText(vi ? "Chưa kiểm tra được cập nhật. Hãy thử lại." : "Could not check for updates.");
                }
            });
        };

        betaRowRef[0] = ZaloUi.toggleRow(list, context, vi ? "Nhận beta sớm" : "Receive early betas", "star",
            prefs.getBoolean(ZenReleaseCheck.EARLY_BETA, false), dark, (button, enabled) -> {
                prefs.edit().putBoolean(ZenReleaseCheck.EARLY_BETA, enabled).apply();
                refresh.run();
            });
        list.addView(check);
        check.setOnClickListener(view -> refresh.run());
        list.addView(updateContainer);

        ZenReleaseCheck.Release current = ZenReleaseCheck.cached(context);
        block.bindRelease(current, generation[0]);
        if (current != null) {
            statusText.setText(formatReleaseHeader(current, vi));
        } else {
            statusText.setText(vi ? "Nhấn \"Kiểm tra ngay\" để tìm bản cập nhật mới từ GitHub."
                : "Tap \"Check now\" to check GitHub releases.");
        }
    }

    /** Opens a sleek update notice dialog (triggered by tapping the rocking bell icon). */
    public static void showUpdateDialog(Context context, boolean dark, boolean vi, ZenReleaseCheck.Release release) {
        if (release == null) return;
        float d = context.getResources().getDisplayMetrics().density;
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xFF1A2029 : 0xFFFFFFFF);
        bg.setCornerRadius(20 * d);
        bg.setStroke(Math.max(1, Math.round(d)), dark ? 0x26FFFFFF : 0x18000000);
        card.setBackground(bg);
        int pad = Math.round(18 * d);
        card.setPadding(pad, pad, pad, pad);

        TextView heading = new TextView(context);
        heading.setText((vi ? "Có bản cập nhật mới · " : "Update available · ") + release.version());
        heading.setTextColor(ZaloUi.primaryText(context, dark));
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(heading);

        TextView status = new TextView(context);
        status.setText(release.notes().isEmpty()
            ? (vi ? "Chọn cách tải phù hợp bên dưới." : "Choose how to download below.")
            : release.notes());
        status.setTextColor(ZaloUi.secondaryText(dark));
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        status.setLineSpacing(0f, 1.3f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = Math.round(8 * d);
        card.addView(status, slp);

        UpdateActionBlock block = new UpdateActionBlock(context, dark, vi);
        block.bindRelease(release, 1);
        block.onMessage = status::setText;
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = Math.round(12 * d);
        card.addView(block.root, blp);

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(card);
        dialog.setContentView(scroll);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int maxW = Math.min(context.getResources().getDisplayMetrics().widthPixels - Math.round(32 * d),
                Math.round(420 * d));
            w.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static String formatReleaseHeader(ZenReleaseCheck.Release release, boolean vi) {
        String title = (vi ? "Bản mới: " : "New version: ") + release.version();
        return release.notes().isEmpty() ? title : title + "\n\n" + release.notes();
    }

    private static void openUrl(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (RuntimeException unavailable) {
            Toast.makeText(context, "Không mở được liên kết", Toast.LENGTH_SHORT).show();
        }
    }

    private static void setRowInteractive(View row, boolean enabled) {
        if (row == null) return;
        row.setEnabled(enabled);
        row.setAlpha(enabled ? 1f : .45f);
        if (row instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) setRowInteractive(group.getChildAt(i), enabled);
        }
    }

    // =========================================================================
    // 3-Button Download Stack + Gorgeous Progress Card + Expandable Q&A
    // =========================================================================

    private static final class UpdateActionBlock {
        final LinearLayout root;
        private final Context context;
        private final boolean dark;
        private final boolean vi;
        private final float d;

        private final LinearLayout buttonsWrap;
        private final TextView btnInstallOver;
        private final TextView btnClone;
        private final TextView btnMpp;

        private final LinearLayout progressCard;
        private final TextView progressTitle;
        private final TextView progressMeta;
        private final BeautifulProgressView progressBar;

        private final LinearLayout qaSection;

        private ZenReleaseCheck.Release activeRelease;
        private int generation;
        private boolean downloading;

        java.util.function.Consumer<Boolean> onBusyChanged;
        java.util.function.Consumer<String> onMessage;

        UpdateActionBlock(Context context, boolean dark, boolean vi) {
            this.context = context;
            this.dark = dark;
            this.vi = vi;
            this.d = context.getResources().getDisplayMetrics().density;

            root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);

            // --- Gorgeous Progress Card (hidden until downloading) ---
            progressCard = new LinearLayout(context);
            progressCard.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable pBg = new GradientDrawable();
            pBg.setColor(dark ? 0xFF1F2735 : 0xFFF2F7FF);
            pBg.setCornerRadius(14 * d);
            pBg.setStroke(Math.max(1, Math.round(d)), dark ? 0x3038A1FF : 0x300068FF);
            progressCard.setBackground(pBg);
            progressCard.setPadding(Math.round(14 * d), Math.round(12 * d), Math.round(14 * d), Math.round(14 * d));
            progressCard.setVisibility(View.GONE);

            LinearLayout headerRow = new LinearLayout(context);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            progressTitle = new TextView(context);
            progressTitle.setTextColor(ZaloUi.primaryText(context, dark));
            progressTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            progressTitle.setTypeface(Typeface.DEFAULT_BOLD);
            headerRow.addView(progressTitle, new LinearLayout.LayoutParams(0, -2, 1f));

            progressMeta = new TextView(context);
            progressMeta.setTextColor(dark ? 0xFF66B8FF : 0xFF0068FF);
            progressMeta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            progressMeta.setTypeface(Typeface.DEFAULT_BOLD);
            headerRow.addView(progressMeta);
            progressCard.addView(headerRow, new LinearLayout.LayoutParams(-1, -2));

            progressBar = new BeautifulProgressView(context, dark);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(-1, Math.round(12 * d));
            barLp.topMargin = Math.round(10 * d);
            progressCard.addView(progressBar, barLp);

            LinearLayout.LayoutParams pcLp = new LinearLayout.LayoutParams(-1, -2);
            pcLp.bottomMargin = Math.round(12 * d);
            root.addView(progressCard, pcLp);

            // --- 3 Download Buttons (shown when an update is available) ---
            buttonsWrap = new LinearLayout(context);
            buttonsWrap.setOrientation(LinearLayout.VERTICAL);
            buttonsWrap.setVisibility(View.GONE);

            btnInstallOver = makeUpdateButton(
                vi ? "Tải file Zalo (cài đè bản hiện tại)" : "Download Zalo APK (install over current)",
                true, false);
            btnInstallOver.setOnClickListener(v -> startMainDownload());
            buttonsWrap.addView(btnInstallOver, new LinearLayout.LayoutParams(-1, -2));

            btnClone = makeUpdateButton(
                vi ? "Tải Zalo (Clone không cài đè - tạo thành Zalo thứ 2)"
                    : "Download Zalo (Clone - install as 2nd Zalo)",
                false, false);
            LinearLayout.LayoutParams cloneLp = new LinearLayout.LayoutParams(-1, -2);
            cloneLp.topMargin = Math.round(8 * d);
            btnClone.setOnClickListener(v -> startCloneDownload());
            buttonsWrap.addView(btnClone, cloneLp);

            btnMpp = makeUpdateButton(
                vi ? "Tải Patch .mpp để tự vá bằng Morphe" : "Download Patch .mpp for Morphe",
                false, true);
            LinearLayout.LayoutParams mppLp = new LinearLayout.LayoutParams(-1, -2);
            mppLp.topMargin = Math.round(8 * d);
            btnMpp.setOnClickListener(v -> startMppDownload());
            buttonsWrap.addView(btnMpp, mppLp);

            root.addView(buttonsWrap, new LinearLayout.LayoutParams(-1, -2));

            // --- Q&A Section (always helpful right beneath update controls) ---
            qaSection = buildQaSection();
            LinearLayout.LayoutParams qaLp = new LinearLayout.LayoutParams(-1, -2);
            qaLp.topMargin = Math.round(14 * d);
            root.addView(qaSection, qaLp);
        }

        void bindRelease(ZenReleaseCheck.Release release, int gen) {
            this.activeRelease = release;
            this.generation = gen;
            buttonsWrap.setVisibility(release == null ? View.GONE : View.VISIBLE);
            if (release == null) {
                progressCard.setVisibility(View.GONE);
                progressBar.setActive(false);
            }
            syncButtonsEnabled();
        }

        private void syncButtonsEnabled() {
            boolean enabled = !downloading && activeRelease != null;
            for (TextView btn : new TextView[] {btnInstallOver, btnClone, btnMpp}) {
                btn.setEnabled(enabled);
                btn.setAlpha(enabled ? 1f : 0.45f);
            }
        }

        private void beginProgress(String title) {
            downloading = true;
            syncButtonsEnabled();
            if (onBusyChanged != null) onBusyChanged.accept(true);
            progressTitle.setText(title);
            progressMeta.setText("0%");
            progressBar.reset();
            progressBar.setActive(true);
            progressCard.setVisibility(View.VISIBLE);
        }

        private void updateProgress(int reqGen, int percent, long dl, long total) {
            if (generation != reqGen) return;
            progressBar.setTargetProgress(percent);
            String mbText = total > 0
                ? String.format(Locale.US, "%d%% · %.1f / %.1f MB", percent, dl / 1_048_576f, total / 1_048_576f)
                : (percent + "%");
            progressMeta.setText(mbText);
        }

        private void finishProgress(int reqGen, String message) {
            downloading = false;
            progressBar.setActive(false);
            syncButtonsEnabled();
            if (onBusyChanged != null) onBusyChanged.accept(false);
            if (generation != reqGen) return;
            progressCard.setVisibility(View.GONE);
            if (onMessage != null && message != null) onMessage.accept(message);
        }

        private void startMainDownload() {
            Activity activity = ZaloEnv.activityOf(context);
            ZenReleaseCheck.Release rel = activeRelease;
            if (activity == null || downloading || rel == null) return;
            if (!rel.hasMainApk()) {
                openUrl(context, rel.releasePageUrl());
                return;
            }
            int req = generation;
            boolean beta = ZenPrefs.of(context).getBoolean(ZenReleaseCheck.EARLY_BETA, false);
            beginProgress(vi ? "Đang tải Zalo (cài đè)…" : "Downloading Zalo APK…");
            ZenApkUpdate.downloadMainApk(activity, rel, vi,
                () -> ZenPrefs.of(context).getBoolean(ZenReleaseCheck.EARLY_BETA, false) == beta && generation == req,
                (pct, dl, tot) -> updateProgress(req, pct, dl, tot),
                msg -> finishProgress(req, msg));
        }

        private void startCloneDownload() {
            Activity activity = ZaloEnv.activityOf(context);
            ZenReleaseCheck.Release rel = activeRelease;
            if (activity == null || downloading || rel == null) return;
            if (!rel.hasCloneApk()) {
                if (onMessage != null) {
                    onMessage.accept(vi
                        ? "Bản phát hành này chưa đính kèm APK Clone riêng — đang mở trang tải GitHub…"
                        : "No Clone APK attached on this release — opening GitHub…");
                }
                openUrl(context, rel.releasePageUrl());
                return;
            }
            int req = generation;
            boolean beta = ZenPrefs.of(context).getBoolean(ZenReleaseCheck.EARLY_BETA, false);
            beginProgress(vi ? "Đang tải Zalo Clone…" : "Downloading Zalo Clone…");
            ZenApkUpdate.downloadCloneApk(activity, rel, vi,
                () -> ZenPrefs.of(context).getBoolean(ZenReleaseCheck.EARLY_BETA, false) == beta && generation == req,
                (pct, dl, tot) -> updateProgress(req, pct, dl, tot),
                msg -> finishProgress(req, msg));
        }

        private void startMppDownload() {
            Activity activity = ZaloEnv.activityOf(context);
            ZenReleaseCheck.Release rel = activeRelease;
            if (activity == null || downloading || rel == null) return;
            if (!rel.hasMpp()) {
                openUrl(context, rel.releasePageUrl());
                return;
            }
            int req = generation;
            boolean beta = ZenPrefs.of(context).getBoolean(ZenReleaseCheck.EARLY_BETA, false);
            beginProgress(vi ? "Đang tải Patch .mpp…" : "Downloading Patch .mpp…");
            ZenApkUpdate.downloadMpp(activity, rel, vi,
                () -> ZenPrefs.of(context).getBoolean(ZenReleaseCheck.EARLY_BETA, false) == beta && generation == req,
                (pct, dl, tot) -> updateProgress(req, pct, dl, tot),
                msg -> finishProgress(req, msg));
        }

        private TextView makeUpdateButton(String label, boolean primary, boolean subtleOutline) {
            TextView btn = new TextView(context);
            btn.setText(label);
            btn.setGravity(Gravity.CENTER);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setMinHeight(Math.round(46 * d));
            btn.setPadding(Math.round(14 * d), Math.round(11 * d), Math.round(14 * d), Math.round(11 * d));
            GradientDrawable bg;
            if (primary) {
                bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[] {0xFF0068FF, 0xFF1A8CFF});
                btn.setTextColor(Color.WHITE);
            } else if (subtleOutline) {
                bg = new GradientDrawable();
                bg.setColor(dark ? 0x16FFFFFF : 0x0A0068FF);
                bg.setStroke(Math.max(1, Math.round(d)), dark ? 0x38FFFFFF : 0x330068FF);
                btn.setTextColor(dark ? 0xFFDCEBFF : 0xFF0A4DA6);
            } else {
                bg = new GradientDrawable();
                bg.setColor(dark ? 0xFF24344A : 0xFFE6F0FF);
                bg.setStroke(Math.max(1, Math.round(d)), dark ? 0x4438A1FF : 0x400068FF);
                btn.setTextColor(dark ? 0xFFEAF4FF : 0xFF0057D6);
            }
            bg.setCornerRadius(13 * d);
            btn.setBackground(bg);
            return btn;
        }

        private LinearLayout buildQaSection() {
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(dark ? 0x14FFFFFF : 0x08000000);
            bg.setCornerRadius(14 * d);
            bg.setStroke(Math.max(1, Math.round(d)), dark ? 0x1FFFFFFF : 0x14000000);
            box.setBackground(bg);
            box.setPadding(Math.round(14 * d), Math.round(12 * d), Math.round(14 * d), Math.round(12 * d));

            TextView title = new TextView(context);
            title.setText("Q&A");
            title.setTextColor(ZaloUi.primaryText(context, dark));
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setLetterSpacing(0.08f);
            box.addView(title);

            // Q1: Vì sao cài đè không được?
            addQaItem(box,
                vi ? "Vì sao cài đè không được?" : "Why can't I install over current Zalo?",
                vi ? "Android chỉ cho phép cài đè khi bản mới có cùng chữ ký (keystore) và cùng tên gói với bản đang cài trên máy.\n"
                    + "• Nếu máy đang dùng Zalo gốc từ CH Play (hoặc bản vá bằng keystore khác) sẽ báo xung đột gói.\n"
                    + "• Cách xử lý: sao lưu tin nhắn trong Zalo, gỡ bản cũ rồi cài lại bản mới — hoặc dùng nút \"Tải Zalo (Clone)\" ở trên để cài song song Zalo thứ 2 mà không mất dữ liệu."
                    : "Android only allows over-installing when the new APK shares the exact same signing keystore and package name. Back up chats and reinstall cleanly, or use the Clone APK to run a 2nd Zalo side-by-side.",
                null, null);

            View sep = new View(context);
            sep.setBackgroundColor(dark ? 0x1AFFFFFF : 0x14000000);
            LinearLayout.LayoutParams sepLp = new LinearLayout.LayoutParams(-1, Math.max(1, Math.round(d)));
            sepLp.topMargin = Math.round(8 * d);
            sepLp.bottomMargin = Math.round(8 * d);
            box.addView(sep, sepLp);

            // Q2: Vá bằng Morphe như thế nào?
            addQaItem(box,
                vi ? "Vá bằng Morphe như thế nào?" : "How to patch with Morphe?",
                vi ? "1. Tải file Patch .mpp ở nút bên trên (lưu tại Download/ZenZalo).\n"
                    + "2. Mở ứng dụng Morphe Manager → chọn nguồn Patch vừa tải → chọn app Zalo và bấm Vá (Patch)."
                    : "1. Download the .mpp patch file above (saved in Download/ZenZalo).\n"
                    + "2. Open Morphe Manager, load the .mpp bundle, select Zalo and tap Patch.",
                vi ? "Mở hướng dẫn chi tiết trên GitHub ↗" : "Open patching guide on GitHub ↗",
                ZenReleaseCheck.GUIDE_URL);

            return box;
        }

        private void addQaItem(LinearLayout parent, String question, String answer, String linkLabel, String linkUrl) {
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
            ilp.topMargin = Math.round(6 * d);

            LinearLayout qRow = new LinearLayout(context);
            qRow.setOrientation(LinearLayout.HORIZONTAL);
            qRow.setGravity(Gravity.CENTER_VERTICAL);
            qRow.setPadding(0, Math.round(4 * d), 0, Math.round(4 * d));

            TextView qText = new TextView(context);
            qText.setText("• " + question);
            qText.setTextColor(ZaloUi.primaryText(context, dark));
            qText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            qText.setTypeface(Typeface.DEFAULT_BOLD);
            qRow.addView(qText, new LinearLayout.LayoutParams(0, -2, 1f));

            TextView chevron = new TextView(context);
            chevron.setText("▾");
            chevron.setTextColor(ZaloUi.secondaryText(dark));
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            qRow.addView(chevron);
            item.addView(qRow, new LinearLayout.LayoutParams(-1, -2));

            LinearLayout answerBox = new LinearLayout(context);
            answerBox.setOrientation(LinearLayout.VERTICAL);
            answerBox.setPadding(Math.round(10 * d), Math.round(4 * d), 0, Math.round(2 * d));
            answerBox.setVisibility(View.GONE);

            TextView aText = new TextView(context);
            aText.setText(answer);
            aText.setTextColor(ZaloUi.secondaryText(dark));
            aText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            aText.setLineSpacing(0f, 1.32f);
            answerBox.addView(aText);

            if (linkLabel != null && linkUrl != null) {
                TextView link = new TextView(context);
                link.setText(linkLabel);
                link.setTextColor(dark ? 0xFF66B8FF : 0xFF0068FF);
                link.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                link.setTypeface(Typeface.DEFAULT_BOLD);
                link.setPadding(0, Math.round(8 * d), 0, Math.round(4 * d));
                link.setOnClickListener(v -> openUrl(context, linkUrl));
                answerBox.addView(link);
            }

            item.addView(answerBox, new LinearLayout.LayoutParams(-1, -2));
            qRow.setOnClickListener(v -> {
                boolean open = answerBox.getVisibility() != View.VISIBLE;
                answerBox.setVisibility(open ? View.VISIBLE : View.GONE);
                chevron.setText(open ? "▴" : "▾");
            });
            parent.addView(item, ilp);
        }
    }

    // =========================================================================
    // Gorgeous Animated Gradient + Shimmer Capsule Progress Bar
    // =========================================================================

    private static final class BeautifulProgressView extends View {
        private final boolean dark;
        private final float d;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final RectF fillRect = new RectF();

        private float targetProgress;
        private float displayedProgress;
        private boolean active;
        private boolean animScheduled;
        private long startMs = SystemClock.uptimeMillis();

        private final Runnable frame = new Runnable() {
            @Override public void run() {
                animScheduled = false;
                if (!isAttachedToWindow() || !active) return;
                displayedProgress += (targetProgress - displayedProgress) * 0.22f;
                if (Math.abs(targetProgress - displayedProgress) < 0.08f) {
                    displayedProgress = targetProgress;
                }
                invalidate();
                scheduleNext();
            }
        };

        BeautifulProgressView(Context context, boolean dark) {
            super(context);
            this.dark = dark;
            this.d = context.getResources().getDisplayMetrics().density;
            trackPaint.setColor(dark ? 0x26FFFFFF : 0x1A0068FF);
        }

        void reset() {
            targetProgress = 0f;
            displayedProgress = 0f;
            startMs = SystemClock.uptimeMillis();
            invalidate();
        }

        void setTargetProgress(int percent) {
            targetProgress = Math.max(0f, Math.min(100f, percent));
            invalidate();
            scheduleNext();
        }

        void setActive(boolean active) {
            this.active = active;
            if (active) {
                startMs = SystemClock.uptimeMillis();
                scheduleNext();
            } else {
                removeCallbacks(frame);
                animScheduled = false;
            }
        }

        private void scheduleNext() {
            if (animScheduled || !active || !isAttachedToWindow()) return;
            animScheduled = true;
            postOnAnimation(frame);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (active) scheduleNext();
        }

        @Override protected void onDetachedFromWindow() {
            removeCallbacks(frame);
            animScheduled = false;
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float r = h * 0.5f;

            // Track capsule
            trackRect.set(0f, 0f, w, h);
            canvas.drawRoundRect(trackRect, r, r, trackPaint);

            float fraction = Math.max(0.03f, displayedProgress / 100f);
            float fillW = Math.max(h, w * fraction);
            fillRect.set(0f, 0f, fillW, h);

            // Multi-stop electric blue -> cyan gradient
            fillPaint.setShader(new LinearGradient(0f, 0f, Math.max(fillW, w * 0.4f), 0f,
                new int[] {0xFF005BE8, 0xFF1A9BFF, 0xFF3EE4FF},
                new float[] {0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(fillRect, r, r, fillPaint);

            // Animated glass shimmer sweeping cleanly inside the filled bar
            if (active) {
                float cycle = ((SystemClock.uptimeMillis() - startMs) % 1350L) / 1350f;
                float bandW = Math.max(42f * d, fillW * 0.36f);
                float sx = -bandW + (fillW + bandW * 2f) * cycle;
                shimmerPaint.setShader(new LinearGradient(sx, 0f, sx + bandW, h,
                    new int[] {0x00FFFFFF, 0x7AFFFFFF, 0x00FFFFFF},
                    new float[] {0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                canvas.save();
                android.graphics.Path clip = new android.graphics.Path();
                clip.addRoundRect(fillRect, r, r, android.graphics.Path.Direction.CW);
                canvas.clipPath(clip);
                canvas.drawRect(fillRect, shimmerPaint);
                canvas.restore();
            }

            // Crisp glowing leading tip highlight
            glowPaint.setColor(0xCCFFFFFF);
            canvas.drawCircle(fillW - r, r, r * 0.42f, glowPaint);
        }
    }
}
