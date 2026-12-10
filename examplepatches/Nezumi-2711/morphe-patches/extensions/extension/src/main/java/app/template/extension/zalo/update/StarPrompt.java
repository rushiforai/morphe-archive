package app.template.extension.zalo.update;

import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Bitmap;
import android.graphics.Outline;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.Browser;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Asks the user once in a while to star the repository on GitHub. First due 14 days after the first
 * launch with the patch, then every 14 days until the user stars or picks "Don't ask again". Shown
 * only over Zalo's launcher Activity, about 5 seconds after it resumes, never during a call, at most
 * once per session, and never in a session where {@link UpdateChecker} has a dialog (that one wins).
 * No network access.
 */
final class StarPrompt {
    private StarPrompt() { }

    private static final String TAG = "StarPrompt";
    private static final String REPO_URL = "https://github.com/Nezumi-2711/morphe-patches";
    private static final long INTERVAL_MS = 14L * 24 * 60 * 60 * 1000;
    private static final long SHOW_DELAY_MS = 5000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static boolean scheduled;

    /** Main process only, from {@link UpdateChecker#install}: records the first launch once. */
    static void init(Context context) {
        try {
            android.content.SharedPreferences prefs = NezumiPrefs.of(context);
            if (!prefs.contains(NezumiPrefs.STAR_FIRST_LAUNCH)) {
                prefs.edit().putLong(NezumiPrefs.STAR_FIRST_LAUNCH, System.currentTimeMillis()).apply();
            }
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "init failed", failure);
        }
    }

    static void onResumed(Activity activity) {
        try {
            resumed = new WeakReference<>(activity);
            if (scheduled || !eligible(activity)) return;
            scheduled = true;
            MAIN.postDelayed(() -> {
                scheduled = false;
                try {
                    Activity current = resumed.get();
                    if (current == activity && eligible(activity)) show(activity);
                } catch (Throwable failure) {
                    NezumiLog.swallowed(Patch.CORE, TAG, "show failed", failure);
                }
            }, SHOW_DELAY_MS);
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "resume hook failed", failure);
        }
    }

    static void onPaused(Activity activity) {
        if (resumed.get() == activity) resumed = new WeakReference<>(null);
    }

    private static boolean eligible(Activity activity) {
        if (UpdateChecker.sessionBusy() || !UpdateChecker.isUsable(activity)) return false;
        android.content.SharedPreferences prefs = NezumiPrefs.of(activity);
        if (prefs.getBoolean(NezumiPrefs.STAR_DONE, false)) return false;
        long now = System.currentTimeMillis();
        long first = prefs.getLong(NezumiPrefs.STAR_FIRST_LAUNCH, 0);
        long due = prefs.getLong(NezumiPrefs.STAR_NEXT_DUE, 0);
        if (due <= 0) due = first + INTERVAL_MS;
        if (first <= 0 || now < due) return false;
        return isLauncher(activity) && !inCall(activity);
    }

    /** True for the Activity (or the alias's target) that Zalo's launcher intent resolves to. */
    private static boolean isLauncher(Activity activity) {
        PackageManager pm = activity.getPackageManager();
        Intent intent = pm.getLaunchIntentForPackage(activity.getPackageName());
        ComponentName launch = intent == null ? null : intent.getComponent();
        if (launch == null) return false;
        String name = activity.getClass().getName();
        if (launch.getClassName().equals(name)) return true;
        try {
            String target = pm.getActivityInfo(launch, 0).targetActivity;
            return name.equals(target);
        } catch (PackageManager.NameNotFoundException | RuntimeException failure) {
            return false;
        }
    }

    /** Zalo calls put the audio system in a communication or ringing mode; no permission needed. */
    private static boolean inCall(Context context) {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        return audio != null && audio.getMode() != AudioManager.MODE_NORMAL;
    }

    private static void defer(Context context) {
        NezumiPrefs.of(context).edit()
            .putLong(NezumiPrefs.STAR_NEXT_DUE, System.currentTimeMillis() + INTERVAL_MS).apply();
    }

    private static void done(Context context) {
        NezumiPrefs.of(context).edit().putBoolean(NezumiPrefs.STAR_DONE, true).apply();
    }

    private static void show(Activity context) {
        UpdateChecker.shownThisSession = true;
        // Due moves forward at once, so a crash or a kill while it is open does not repeat it next launch.
        defer(context);
        boolean dark = ZaloUi.isDarkMode(context);
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 22), ZaloUi.px(context, 20), ZaloUi.px(context, 16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(ZaloUi.px(context, 12));
        box.setBackground(background);

        // Header row: title and body on the left, repository avatar on the right.
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = ZaloUi.text(context, vietnamese ? "Bạn thấy Nezumi's Patch hữu ích?" : "Enjoying Nezumi's Patch?", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        texts.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView body = ZaloUi.text(context, vietnamese ? "Một ⭐ trên GitHub giúp dự án rất nhiều. Cảm ơn bạn!"
            : "A ⭐ on GitHub helps the project a lot. Thank you!", dark);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyParams.topMargin = ZaloUi.px(context, 8);
        texts.addView(body, bodyParams);

        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        textsParams.rightMargin = ZaloUi.px(context, 6);
        header.addView(texts, textsParams);
        ImageView avatar = createAvatar(context);
        if (avatar != null) {
            int size = ZaloUi.px(context, 58);
            header.addView(avatar, new LinearLayout.LayoutParams(size, size));
        }
        box.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView star = ZaloUi.button(context, vietnamese ? "⭐ Star trên GitHub" : "⭐ Star on GitHub", true, dark);
        LinearLayout.LayoutParams starParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        starParams.topMargin = ZaloUi.px(context, 14);
        box.addView(star, starParams);

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView never = ZaloUi.text(context, vietnamese ? "Đừng hỏi lại" : "Don't ask again", dark);
        never.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        never.setTextColor(ZaloUi.accentColor(dark));
        never.setSingleLine(true);
        never.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 9), ZaloUi.px(context, 4), ZaloUi.px(context, 9));
        never.setClickable(true);
        actions.addView(never, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView later = ZaloUi.button(context, vietnamese ? "Để sau" : "Later", false, dark);
        actions.addView(later, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = ZaloUi.px(context, 8);
        box.addView(actions, actionsParams);

        // Back, tap outside and "Later" leave the 14-day due set above; only Star and "Don't ask again" end it.
        star.setOnClickListener(clicked -> {
            dialog.dismiss();
            done(context);
            Browser.open(context, REPO_URL, Patch.CORE);
        });
        never.setOnClickListener(clicked -> {
            dialog.dismiss();
            done(context);
        });
        later.setOnClickListener(clicked -> dialog.dismiss());

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            dialog.setOnShowListener(shown -> {
                int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(context, 48),
                    ZaloUi.px(context, 340));
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            });
        }
        dialog.show();
    }

    /** Round, static avatar. Null when the art cannot be decoded. */
    private static ImageView createAvatar(Context context) {
        Bitmap bitmap = StarArt.decode();
        if (bitmap == null) return null;
        final ImageView view = new ImageView(context);
        view.setImageBitmap(bitmap);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setContentDescription("Nezumi");
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                outline.setOval(0, 0, v.getWidth(), v.getHeight());
            }
        });
        return view;
    }
}
