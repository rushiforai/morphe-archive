package app.template.extension.zalo.vault;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import app.template.extension.zalo.ui.ZaloUi;

/**
 * The backup vault playing by itself, for What's new: the charts, a tap on "Video", one video opened, then two
 * files deleted. These are the real pages ({@link VaultDashboard}, {@link VaultFiles}, {@link VaultPreview}) with
 * made-up files, shrunk; nothing is read from or sent to the server.
 */
public final class VaultTour extends FrameLayout {
    /** Width the pages are laid out for, as on a phone. */
    private static final int WIDTH_DP = 400;
    private static final long MB = 1L << 20;
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final int SLIDE_MS = 280;

    private final Context context;
    private final boolean dark;
    private final boolean vi;
    private final FrameLayout screen;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** When the next {@link #then} runs, from the start of the round. */
    private long clock;
    private View finger;
    private List<VaultEntry> bucket;
    private VaultDashboard dashboard;
    private VaultFiles files;

    public VaultTour(Context context, boolean dark, boolean vi) {
        super(context);
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        screen = new FrameLayout(context);
        screen.setPivotX(0);
        screen.setPivotY(0);
        addView(screen);
        build();
    }

    // ==================== frame ====================

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        float scale = scale(width);
        screen.setScaleX(scale);
        screen.setScaleY(scale);
        screen.measure(MeasureSpec.makeMeasureSpec(px(WIDTH_DP), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(Math.round(height / scale), MeasureSpec.EXACTLY));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        screen.layout(0, 0, screen.getMeasuredWidth(), screen.getMeasuredHeight());
    }

    private float scale(int width) {
        return width <= 0 ? 1 : (float) width / px(WIDTH_DP);
    }

    /** The pages are to look at: touches go to the carousel, for its swipe. */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        // "Remove animations" on: a still dashboard.
        if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
        play();
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null);
        super.onDetachedFromWindow();
    }

    // ==================== story ====================

    private void build() {
        screen.removeAllViews();
        long now = System.currentTimeMillis();
        bucket = sampleBucket(now);
        dashboard = new VaultDashboard(context, vi ? "Kho sao lưu" : "Backup vault", dark, vi, () -> { });
        dashboard.render(sampleStatus(now), bucket);
        files = new VaultFiles(context, dark, vi, VaultEntry.Kind.VIDEO, null, () -> bucket);
        files.filter();
        addPage(dashboard.page);
        finger = new View(context);
        GradientDrawable touch = new GradientDrawable();
        touch.setShape(GradientDrawable.OVAL);
        touch.setColor((ZaloUi.primaryText(context, dark) & 0x00FFFFFF) | 0x40000000);
        finger.setBackground(touch);
        finger.setAlpha(0);
        // On top of pages added later, without the shadow.
        finger.setElevation(px(8));
        finger.setOutlineProvider(null);
        screen.addView(finger, new FrameLayout.LayoutParams(px(38), px(38)));
    }

    private void play() {
        clock = 0;
        // Before the first scroll shows them.
        then(0, () -> {
            for (int card = 1; card <= 3; card++) for (View bar : bars(card)) grow(bar, 0, 0);
        });
        // The cards of the dashboard: 0 overview, 1 storage, 2 months, 3 conversations.
        for (int card = 1; card <= 3; card++) {
            int shown = card;
            then(card == 1 ? 1300 : 1700, () -> scrollTo(shown));
            then(350, () -> {
                for (View bar : bars(shown)) grow(bar, 1, 800);
            });
        }
        then(1700, () -> scrollTo(1));
        then(1100, () -> { });
        // The first part of the first bar is "Video".
        tap(() -> dashboard.list.getChildAt(1).findViewWithTag(VaultEntry.Kind.VIDEO.ordinal()));
        View[] pages = new View[2];
        then(0, () -> slideIn(pages[0] = addPage(files.page)));
        then(1400, () -> { });

        tap(() -> ((ViewGroup) files.list.getChildAt(0)).getChildAt(2));
        SeekBar position = new SeekBar(context);
        then(0, () -> slideIn(pages[1] = addPage(preview(position))));
        then(350, () -> ObjectAnimator.ofInt(position, "progress", 0, 420).setDuration(2300).start());
        then(2300, () -> pages[1].animate().translationX(screen.getWidth()).setDuration(SLIDE_MS)
            .withEndAction(() -> screen.removeView(pages[1])).start());
        then(700, () -> { });

        tap(() -> files.chips.getChildAt(0));
        then(0, () -> {
            files.kind = null;
            files.filter();
        });
        then(900, () -> { });
        tap(() -> ((ViewGroup) files.list.getChildAt(0)).getChildAt(0));
        then(0, () -> tick(0));
        // The delete bar covers the second row.
        then(450, () -> files.list.smoothScrollToPositionFromTop(1, 0, 350));
        then(600, () -> { });
        tap(() -> ((ViewGroup) files.list.getChildAt(1 - files.list.getFirstVisiblePosition())).getChildAt(0));
        then(0, () -> tick(1));
        then(800, () -> { });

        tap(() -> files.delete);
        View[] question = new View[1];
        then(0, () -> {
            screen.addView(question[0] = question());
            // Now, behind the question: later, the bar going away makes the list restore its old position.
            files.list.setSelection(0);
        });
        then(1500, () -> { });
        tap(() -> question[0].findViewWithTag("yes"));
        then(0, () -> {
            screen.removeView(question[0]);
            List<VaultEntry> gone = new ArrayList<>(files.rows.chosen.values());
            bucket.removeAll(gone);
            files.rows.chosen.clear();
            files.filter();
            toast(VaultDelete.done(gone.size(), VaultDelete.bytes(gone), vi));
        });
        // The next round starts when the fade is really over: on a clock of its own, a late fade would blank it.
        then(2100, () -> screen.animate().alpha(0).setDuration(250).withEndAction(() -> {
            if (!isAttachedToWindow()) return;
            build();
            screen.setAlpha(1);
            play();
        }).start());
    }

    /** Runs {@code action} {@code delay} ms after the one before it. */
    private void then(long delay, Runnable action) {
        clock += delay;
        handler.postDelayed(action, clock);
    }

    /** A finger on the middle of {@code target}, looked up at that moment. */
    private void tap(Supplier<View> target) {
        then(0, () -> {
            View view = target.get();
            // Nothing there (a very small screen, a huge font): go on without the finger.
            if (view == null) return;
            int[] own = new int[2];
            int[] other = new int[2];
            getLocationInWindow(own);
            view.getLocationInWindow(other);
            float scale = scale(getWidth());
            finger.setTranslationX((other[0] - own[0]) / scale + (view.getWidth() - finger.getWidth()) / 2f);
            finger.setTranslationY((other[1] - own[1]) / scale + (view.getHeight() - finger.getHeight()) / 2f);
            finger.setScaleX(0.6f);
            finger.setScaleY(0.6f);
            finger.animate().alpha(1).scaleX(1).scaleY(1).setDuration(180)
                .withEndAction(() -> finger.animate().alpha(0).setStartDelay(120).setDuration(150)
                    .withEndAction(() -> finger.animate().setStartDelay(0)).start()).start();
        });
        then(420, () -> { });
    }

    private void tick(int position) {
        VaultEntry entry = (VaultEntry) files.rows.getItem(position);
        files.rows.chosen.put(entry.key, entry);
        files.rows.notifyDataSetChanged();
        files.showChosen();
    }

    // ==================== pages ====================

    /** Takes the content out of a page that is not shown, and lays it over the others. */
    private View addPage(Dialog page) {
        ViewGroup content = page.findViewById(android.R.id.content);
        View view = content.getChildAt(0);
        content.removeView(view);
        // No status bar here.
        view.setOnApplyWindowInsetsListener(null);
        screen.addView(view, VaultViews.fill());
        return view;
    }

    private void slideIn(View page) {
        page.setTranslationX(screen.getWidth());
        page.animate().translationX(0).setDuration(SLIDE_MS).start();
    }

    private void scrollTo(int card) {
        ScrollView scroll = (ScrollView) dashboard.list.getParent();
        ObjectAnimator.ofInt(scroll, "scrollY", dashboard.list.getChildAt(card).getTop() - px(12)).setDuration(900).start();
    }

    /** The coloured bars of a dashboard card: their parts are tagged with the kind, see {@link VaultCharts#parts}. */
    private List<View> bars(int card) {
        List<View> out = new ArrayList<>();
        collect(dashboard.list.getChildAt(card), out);
        return out;
    }

    private static void collect(View view, List<View> out) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int child = 0; child < group.getChildCount(); child++) {
            if (group.getChildAt(child).getTag() instanceof Integer) {
                out.add(group);
                return;
            }
            collect(group.getChildAt(child), out);
        }
    }

    private static void grow(View bar, float to, int duration) {
        boolean upwards = ((LinearLayout) bar).getOrientation() == LinearLayout.VERTICAL;
        bar.setPivotX(0);
        bar.setPivotY(bar.getHeight());
        if (upwards) bar.animate().scaleY(to).setDuration(duration).start();
        else bar.animate().scaleX(to).setDuration(duration).start();
    }

    /** The preview of the first file, with a drawn picture for the video. */
    private Dialog preview(SeekBar position) {
        VaultPreview preview = new VaultPreview(context, (VaultEntry) files.rows.getItem(0), dark, vi, () -> { });
        LinearLayout player = new LinearLayout(context);
        player.setOrientation(LinearLayout.VERTICAL);
        player.setGravity(Gravity.CENTER_HORIZONTAL);
        View picture = new View(context);
        picture.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] { 0xFF7FB6E8, 0xFFE9C98F, 0xFF4F9A6B }));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(px(150), 0, 1);
        params.topMargin = px(8);
        player.addView(picture, params);
        position.setMax(1000);
        player.addView(VaultPlayer.controls(dark, ZaloUi.button(context, vi ? "Dừng" : "Pause", false, dark), position));
        preview.stage.addView(player, VaultViews.fill());
        preview.addActions();
        return preview.page;
    }

    private View question() {
        FrameLayout dim = new FrameLayout(context);
        dim.setBackgroundColor(0x99000000);
        LinearLayout box = ZaloUi.confirmBox(context, dark, VaultDelete.question(files.rows.chosen.values(), vi),
            VaultDelete.warning(files.rows.chosen.values(), vi), vi ? "Huỷ" : "Cancel", vi ? "Xoá" : "Delete", () -> { }, () -> { });
        ViewGroup buttons = (ViewGroup) box.getChildAt(box.getChildCount() - 1);
        buttons.getChildAt(buttons.getChildCount() - 1).setTag("yes");
        dim.addView(box, new FrameLayout.LayoutParams(px(320), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        return dim;
    }

    private void toast(String message) {
        TextView toast = VaultViews.text(context, true, message, 14);
        toast.setTextColor(0xFFFFFFFF);
        toast.setPadding(px(16), px(9), px(16), px(9));
        toast.setBackground(ZVaultSettings.rounded(0xFF323232, 18, context));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = px(22);
        screen.addView(toast, params);
    }

    // ==================== made-up files ====================

    private static VaultStatus sampleStatus(long now) {
        VaultStatus status = new VaultStatus();
        status.setUp = status.online = status.wifi = status.wifiOnly = status.messagesOn = true;
        status.files = 160;
        status.lastUpload = now - 5 * 60_000;
        status.messages = 12_480;
        status.messagesAt = now - 12 * 60_000;
        status.server = "s3.example.com · chat-files";
        status.listedAt = now - 2 * 60_000;
        return status;
    }

    private List<VaultEntry> sampleBucket(long now) {
        String[] chats = vi ? new String[] { "Nhóm Gia đình", "Minh Anh", "Dự án Mèo", "Hội bạn cấp 3" }
            : new String[] { "Family", "Alex", "Cat project", "School friends" };
        List<VaultEntry> out = new ArrayList<>();
        out.add(sample(VaultContent.VIDEO, "a.mp4", chats, 0, 191.4, now - (long) (5.31 * DAY)));
        out.add(sample(VaultContent.VIDEO, "b.mp4", chats, 1, 172.2, now - (long) (11.62 * DAY)));
        VaultEntry report = sample(VaultContent.FILE, "c.pdf", chats, 2, 96.5, now - (long) (3.17 * DAY));
        report.title = vi ? "Báo cáo quý 4.pdf" : "Q4 report.pdf";
        out.add(report);
        out.add(sample(VaultContent.VIDEO, "d.mp4", chats, 3, 84, now - (long) (18.44 * DAY)));
        // The rest only fills the charts: more recent months hold more.
        for (int index = 0; index < 156; index++) {
            int type = index % 13 == 0 ? VaultContent.VOICE : index % 4 == 0 ? VaultContent.FILE
                : index % 4 == 1 ? VaultContent.VIDEO : VaultContent.PHOTO;
            double size = type == VaultContent.VIDEO ? 58 : type == VaultContent.FILE ? 26 : type == VaultContent.PHOTO ? 7 : 6;
            out.add(sample(type, "e", chats, new int[] { 0, 0, 0, 1, 1, 2, 3 }[index % 7], size, now - (long) (Math.pow(index / 156.0, 1.4) * 170 * DAY)));
        }
        VaultEntry messages = new VaultEntry();
        messages.key = "messages";
        messages.type = VaultContent.MESSAGES;
        messages.size = 96 * MB;
        messages.uploadedAt = now;
        out.add(messages);
        return out;
    }

    private static VaultEntry sample(int type, String path, String[] chats, int chat, double megabytes, long time) {
        VaultEntry entry = new VaultEntry();
        entry.key = path + time;
        entry.type = type;
        entry.path = path;
        entry.owner = "sample" + chat;
        entry.name = chats[chat];
        entry.size = (long) (megabytes * MB);
        entry.sentAt = entry.uploadedAt = time;
        return entry;
    }

    private int px(float dp) {
        return ZaloUi.px(context, dp);
    }
}
