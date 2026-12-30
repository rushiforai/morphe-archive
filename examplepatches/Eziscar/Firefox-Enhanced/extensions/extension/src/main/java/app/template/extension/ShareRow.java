package app.template.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.PathShape;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The current page with share and copy buttons, while the address bar is being edited. */
public final class ShareRow {
    private ShareRow() {}

    private static final String TAG = "fxmods_share_row";
    private static boolean wasEditing;
    static volatile Object state;

    /** Called by the patch each time Firefox makes a new browser state. */
    public static void state(Object made) {
        state = made;
    }

    /** True while the address bar is being typed in. */
    static boolean editing(Activity activity, View root) {
        // Firefox's own state stays in edit mode after the keyboard is closed.
        if (Boolean.TRUE.equals(Motion.searching())) {
            View bar = FirefoxMods.find(activity, root, "composable_toolbar");
            if (bar != null && bar.isShown()) return true;
        }
        View focus = Weather.typing(root) ? root.findFocus() : null;
        // Typing on a website or in an ordinary text field is not editing the address.
        boolean editing = focus != null && !(focus instanceof EditText) && !web(focus);
        View find = FirefoxMods.find(activity, root, "findInPageView");
        return editing && (find == null || !find.isShown());
    }

    static void update(Activity activity, View root) {
        boolean editing = editing(activity, root);
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        View row = content.findViewWithTag(TAG);
        if (editing && !wasEditing) {
            String[] page = page();
            if (page != null) row = show(activity, content, page[0], page[1]);
        } else if (!editing && row != null) {
            dismiss(content, row);
            row = null;
        }
        wasEditing = editing;
        if (row != null) place(activity, root, content, row);
    }

    /** Fades the card away. The tag goes first, so it is never found again while leaving. */
    private static void dismiss(ViewGroup content, View row) {
        row.setTag(null);
        row.animate().alpha(0).translationY(row.getHeight() / 3f).setDuration(140)
                .withEndAction(() -> content.removeView(row)).start();
    }

    private static boolean web(View view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("org.mozilla.geckoview.GeckoView")) return true;
        }
        return view.getParent() instanceof View && web((View) view.getParent());
    }

    /**
     * Suggestions start next to the address bar, so the card goes to the other end: just above
     * the keyboard, or under the status bar when the address bar is at the bottom.
     */
    private static void place(Activity activity, View root, ViewGroup content, View row) {
        float dp = activity.getResources().getDisplayMetrics().density;
        View bar = FirefoxMods.find(activity, root, "composable_toolbar");
        int[] at = new int[2], base = new int[2];
        content.getLocationInWindow(base);
        boolean top = true;
        if (bar != null && bar.isShown()) {
            bar.getLocationInWindow(at);
            top = at[1] < root.getHeight() / 2;
        }
        int keyboard, status = 0;
        WindowInsets insets = root.getRootWindowInsets();
        if (Build.VERSION.SDK_INT >= 30 && insets != null) {
            keyboard = insets.getInsets(WindowInsets.Type.ime()).bottom;
            status = insets.getInsets(WindowInsets.Type.statusBars()).top;
        } else {
            Rect seen = new Rect();
            root.getWindowVisibleDisplayFrame(seen);
            keyboard = Math.max(0, root.getHeight() - seen.bottom);
            status = seen.top;
        }
        int gap = (int) (8 * dp);
        int below = Math.max(0, base[1] + content.getHeight() - (root.getHeight() - keyboard));
        int bottom = top ? below + gap : 0;
        int above = top ? 0 : Math.max(0, status - base[1]) + gap;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) row.getLayoutParams();
        int gravity = top ? Gravity.BOTTOM : Gravity.TOP;
        if (params.gravity == gravity && params.bottomMargin == bottom
                && params.topMargin == above) return;
        params.gravity = gravity;
        params.bottomMargin = bottom;
        params.topMargin = above;
        row.setLayoutParams(params);
    }

    /** A Material You card: site letter, title and address, then tonal icon buttons. */
    private static View show(Activity activity, ViewGroup content, String url, String title) {
        float dp = activity.getResources().getDisplayMetrics().density;
        boolean night = Reflect.night(activity);
        int text = night ? 0xFFE6E1E5 : 0xFF1D1B20;
        int soft = night ? 0xFFC9C5D0 : 0xFF49454F;
        int tonal = Reflect.system(activity, night ? "system_accent2_700" : "system_accent2_100",
                night ? 0xFF46464F : 0xFFDFE1F0);
        int onTonal = Reflect.system(activity, night ? "system_accent1_100" : "system_accent1_900",
                text);

        LinearLayout row = new LinearLayout(activity);
        row.setTag(TAG);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (12 * dp), (int) (12 * dp), (int) (8 * dp), (int) (12 * dp));
        row.setClickable(true);
        GradientDrawable back = new GradientDrawable();
        back.setColor(Cards.color(activity));
        back.setCornerRadius(28 * dp);
        row.setBackground(back);
        row.setElevation(3 * dp);

        String host = Uri.parse(url).getHost();
        if (host == null) host = url;
        if (host.startsWith("www.")) host = host.substring(4);
        TextView letter = line(activity,
                host.isEmpty() ? "?" : host.substring(0, 1).toUpperCase(), 18, onTonal);
        letter.setGravity(Gravity.CENTER);
        letter.setBackground(circle(tonal));
        row.addView(letter, new LinearLayout.LayoutParams((int) (40 * dp), (int) (40 * dp)));

        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPadding((int) (12 * dp), 0, (int) (4 * dp), 0);
        words.addView(line(activity, title.isEmpty() ? host : title, 16, text));
        words.addView(line(activity, url, 13, soft));
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));

        button(activity, row, icon(activity, "mozac_ic_share_android_24"), "Share", tonal, onTonal, () -> {
            Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, url).putExtra(Intent.EXTRA_SUBJECT, title);
            activity.startActivity(Intent.createChooser(send, null));
        });
        button(activity, row, copyIcon(dp), "Copy link", tonal, onTonal, () -> {
            ClipboardManager clipboard =
                    (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText(title, url));
            // Android 13 and later show their own "copied" message.
            if (Build.VERSION.SDK_INT < 33) {
                Toast.makeText(activity, "Link copied", Toast.LENGTH_SHORT).show();
            }
        });
        button(activity, row, closeIcon(dp), "Close", 0, soft,
                () -> dismiss(content, row));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        params.leftMargin = params.rightMargin = (int) (12 * dp);
        content.addView(row, params);
        row.setAlpha(0);
        row.setTranslationY(32 * dp);
        row.animate().alpha(1).translationY(0).setDuration(300)
                .setInterpolator(Motion.EASE).start();
        return row;
    }

    private static GradientDrawable circle(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        return shape;
    }

    private static TextView line(Context context, String value, int size, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    private static Drawable icon(Activity activity, String name) {
        int id = activity.getResources()
                .getIdentifier(name, "drawable", activity.getPackageName());
        return id == 0 ? null : activity.getDrawable(id).mutate();
    }

    /** Drawn here: Firefox builds don't all carry the same icons. */
    private static Drawable copyIcon(float dp) {
        Path path = new Path();
        path.addRoundRect(new RectF(8, 8, 20, 21), 2, 2, Path.Direction.CW);
        path.moveTo(16, 4);
        path.lineTo(6, 4);
        path.quadTo(4, 4, 4, 6);
        path.lineTo(4, 17);
        return strokes(path, dp);
    }

    private static Drawable closeIcon(float dp) {
        Path path = new Path();
        path.moveTo(6, 6);
        path.lineTo(18, 18);
        path.moveTo(18, 6);
        path.lineTo(6, 18);
        return strokes(path, dp);
    }

    /** An icon from a path on a 24 by 24 grid. */
    private static Drawable strokes(Path path, float dp) {
        ShapeDrawable drawable = new ShapeDrawable(new PathShape(path, 24, 24));
        drawable.getPaint().setStyle(Paint.Style.STROKE);
        // The path is scaled with the shape, so the width is in grid units.
        drawable.getPaint().setStrokeWidth(2);
        drawable.getPaint().setStrokeCap(Paint.Cap.ROUND);
        drawable.getPaint().setAntiAlias(true);
        drawable.getPaint().setColor(0xFFFFFFFF);
        drawable.setIntrinsicWidth((int) (20 * dp));
        drawable.setIntrinsicHeight((int) (20 * dp));
        return drawable;
    }

    /** A 48 dp touch target with a 40 dp circle, using one of Firefox's own icons. */
    private static void button(Activity activity, LinearLayout row, Drawable icon, String label,
            int back, int color, Runnable action) {
        float dp = activity.getResources().getDisplayMetrics().density;
        ImageView view = new ImageView(activity);
        view.setImageDrawable(icon);
        view.setColorFilter(color);
        view.setContentDescription(label);
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = (int) (4 * dp), pad = (int) (14 * dp);
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33888888),
                new InsetDrawable(circle(back), inset), new InsetDrawable(circle(-1), inset)));
        view.setPadding(pad, pad, pad, pad);
        view.setOnClickListener(v -> action.run());
        row.addView(view, new LinearLayout.LayoutParams((int) (48 * dp), (int) (48 * dp)));
    }

    /**
     * Address and title of the open tab, or null. Read from the printed form of Firefox's
     * browser state, whose names stay the same while its class names change every build.
     */
    static String[] page() {
        try {
            if (state == null) {
                android.util.Log.w("FirefoxMods", "No browser state seen yet");
                return null;
            }
            String all = state.toString();
            Matcher selected = Pattern.compile("selectedTabId=([\\w-]+)").matcher(all);
            if (!selected.find()) return null;
            Matcher tab = Pattern.compile("\\(id=" + Pattern.quote(selected.group(1))
                    + ", content=ContentState\\(url=(.*?), private=\\w+, title=(.*?), \\w+=",
                    Pattern.DOTALL).matcher(all);
            if (!tab.find() || !tab.group(1).startsWith("http")) return null;
            return new String[] {tab.group(1), tab.group(2)};
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not read the open page", e);
            return null;
        }
    }
}
