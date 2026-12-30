package app.voidhack.extension.applemusic.mornye;

import android.app.Activity;
import android.app.Dialog;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Tải xuống qua Mornye: mở thẳng màn hình tìm kiếm của Mornye (mornye://search?q=...) với tên bài hát
 * hoặc album kèm nghệ sĩ. Có hai lối vào: menu ba chấm của bài hát và nút tải xuống ở trang album/danh sách phát.
 */
public final class MornyeDownload {
    private static final String MORNYE_PACKAGE = "com.zarz.mornye";
    private static final Set<Window> ATTACHED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<String, Integer> IDS = new HashMap<>();

    private static WeakReference<View> armed = new WeakReference<>(null);
    private static float downX, downY;

    private MornyeDownload() {}

    // ---- Khởi tạo ----

    public static void init(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) {
                attach(activity);
                warmUp(activity);
            }
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    // ---- Mornye chạy theo Apple Music ----

    // Task đã làm nóng Mornye. Tiến trình có thể còn sống nhờ nhạc nền sau khi vuốt tắt app,
    // nên không dùng cờ theo tiến trình: mở lại app là một task mới và phải mở Mornye lại.
    private static int warmedTask = -1;

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("voidhack_mornye", Context.MODE_PRIVATE);
    }

    /** Một công tắc cho cả tính năng: dòng trong menu, lựa chọn ở nút tải album và việc chạy cùng app. */
    public static boolean enabled(Context context) {
        return preferences(context).getBoolean("enabled", true);
    }

    public static void setEnabled(Context context, boolean on) {
        preferences(context).edit().putBoolean("enabled", on).apply();
    }

    public static String text(Context context, String key) {
        return MornyeText.get(context, key);
    }

    /** Mục "Kiểm tra Mornye": mở thử rồi quay lại, hoặc hỏi cài đặt nếu máy chưa có. */
    public static void check(Activity activity) {
        launchBriefly(activity,
                () -> Toast.makeText(activity, MornyeText.get(activity, "installed"), Toast.LENGTH_SHORT).show(),
                () -> promptInstall(activity));
    }

    // Rút ngắn: Mornye chỉ cần kịp tạo Activity (Flutter khởi động trong onCreate) rồi trả Apple Music về.
    private static final long WARM_DELAY_MS = 250, RETURN_MS = 450;

    private static void launchBriefly(Activity activity, Runnable back, Runnable missing) {
        // Phải chỉ đích danh Activity: intent ngầm định ACTION_MAIN bị Android từ chối vì bộ lọc
        // launcher của Mornye không có CATEGORY_DEFAULT.
        Intent launch = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(MORNYE_PACKAGE, MORNYE_PACKAGE + ".MornyeActivity")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        try {
            activity.startActivity(launch);
        } catch (ActivityNotFoundException | SecurityException error) {
            android.util.Log.w("Mornye", "could not start Mornye", error);
            missing.run();
            return;
        }
        // Toast nổi trên cả Mornye nên người dùng thấy lý do màn hình đổi.
        Toast.makeText(activity.getApplicationContext(), MornyeText.get(activity, "starting"),
                Toast.LENGTH_SHORT).show();
        activity.getWindow().getDecorView().postDelayed(() -> {
            bringBack(activity);
            if (back != null) activity.getWindow().getDecorView().postDelayed(back, 300);
        }, RETURN_MS);
    }

    /**
     * Android không cho app này chạy riêng phần Flutter của app khác nếu không mở màn hình của nó, nên mỗi lần
     * Apple Music khởi động mình mở Mornye một thoáng rồi đưa Apple Music trở lại phía trước. Mornye ở lại
     * trong nền, sẵn sàng khi bạn bấm "Tải xuống qua Mornye".
     */
    private static void warmUp(Activity activity) {
        if (!enabled(activity) || activity.getTaskId() == warmedTask) return;
        // Màn hình phụ mở trong task riêng không tính là mở lại app.
        if (warmedTask != -1 && !activity.isTaskRoot()) return;
        warmedTask = activity.getTaskId();
        activity.getWindow().getDecorView().postDelayed(() -> launchBriefly(activity,
                () -> Toast.makeText(activity, MornyeText.get(activity, "launched"), Toast.LENGTH_SHORT).show(),
                () -> {
            // Chưa cài: chỉ hỏi một lần; từ chối (hay đóng hộp thoại) thì các lần mở sau không hỏi nữa.
            if (preferences(activity).getBoolean("asked_install", false) || activity.isFinishing()) return;
            preferences(activity).edit().putBoolean("asked_install", true).apply();
            promptInstall(activity);
        }), WARM_DELAY_MS);
    }

    private static void bringBack(Activity activity) {
        try {
            android.app.ActivityManager manager =
                (android.app.ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
            for (android.app.ActivityManager.AppTask task : manager.getAppTasks()) {
                if (task.getTaskInfo().taskId == activity.getTaskId()) {
                    task.moveToFront();
                    return;
                }
            }
        } catch (Throwable error) {
            android.util.Log.w("Mornye", "cannot bring Apple Music back", error);
        }
    }

    // ---- Menu ba chấm của bài hát (ActionSheetDialogFragment.onViewCreated) ----

    /**
     * Danh sách lệnh của menu là RecyclerView dựng động, nên không chèn vào trong đó. Thay vào đó bọc
     * toàn bộ nội dung bottom sheet vào một LinearLayout dọc và thêm dòng Mornye ngay bên dưới.
     */
    public static void onActionSheet(Object fragment, View root) {
        try {
            Activity activity = activityOf(root.getContext());
            if (activity == null || !enabled(activity)) return;
            Bundle args = (Bundle) fragment.getClass().getMethod("getArguments").invoke(fragment);
            Object item = args == null ? null : args.getSerializable("item");
            String query = songQuery(item);
            // Menu của album, nghệ sĩ... thì bỏ qua; ở Now Playing thì luôn là bài đang nghe.
            if (query == null || !(isSong(item) || nowPlayingOpen(activity))) return;
            // Lúc onViewCreated, hộp thoại chưa gắn view vào đâu cả; đợi gắn xong mới bọc được.
            root.post(() -> {
                try {
                    wrap(activity, root, () -> {
                        try {
                            fragment.getClass().getMethod("dismiss").invoke(fragment);
                        } catch (Exception ignored) {
                            // Không đóng được thì thôi, vẫn mở Mornye.
                        }
                        openSearch(activity, query);
                    });
                } catch (Throwable error) {
                    android.util.Log.w("Mornye", "action sheet row failed", error);
                }
            });
        } catch (Throwable error) {
            android.util.Log.w("Mornye", "action sheet row failed", error);
        }
    }

    // Mã loại của Apple Music: 1 bài hát, 36 chương nhạc cổ điển, 42 bài tự tải lên.
    private static boolean isSong(Object item) {
        String type = call(item, "getContentType");
        return "1".equals(type) || "36".equals(type) || "42".equals(type);
    }

    // Now Playing là một tấm trượt trong màn hình chính: đang mở khi nó nằm ở nửa trên màn hình.
    private static boolean nowPlayingOpen(Activity activity) {
        int playerId = id(activity, "player_root");
        View decor = activity.getWindow().getDecorView();
        View player = playerId == 0 ? null : decor.findViewById(playerId);
        if (player == null || !player.isShown()) return false;
        int[] at = new int[2];
        player.getLocationOnScreen(at);
        return at[1] < decor.getHeight() / 3;
    }

    private static final String WRAPPER = "voidhack_mornye_wrapper";

    private static void wrap(Activity activity, View root, Runnable action) {
        ViewParent parentView = root.getParent();
        if (!(parentView instanceof ViewGroup)) {
            android.util.Log.w("Mornye", "action sheet has no parent yet");
            return;
        }
        ViewGroup parent = (ViewGroup) parentView;
        if (WRAPPER.equals(parent.getTag())) return; // đã bọc rồi
        int index = parent.indexOfChild(root);
        ViewGroup.LayoutParams outerParams = root.getLayoutParams();
        parent.removeView(root);

        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setTag(WRAPPER);
        // Nội dung cũ chiếm phần còn lại, dòng mới chỉ cao vừa đủ.
        wrapper.addView(root, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        wrapper.addView(row(activity, root, action),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(wrapper, index, outerParams);
    }

    private static View row(Activity activity, View root, Runnable action) {
        float d = activity.getResources().getDisplayMetrics().density;
        int color = textColor(activity);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Math.round(52 * d));
        row.setPadding(Math.round(20 * d), 0, Math.round(20 * d), 0);
        // Dòng nằm ngoài tấm menu nên cần nền đặc: chữ sáng thì nền tối và ngược lại.
        int itemsId = id(activity, "action_sheet_bottom_items");
        View items = itemsId == 0 ? null : root.findViewById(itemsId);
        if (items != null && items.getBackground() != null && items.getBackground().getConstantState() != null)
            row.setBackground(items.getBackground().getConstantState().newDrawable().mutate());
        else
            row.setBackgroundColor(android.graphics.Color.luminance(color) > 0.5f ? 0xFF1C1C1E : 0xFFF9F9F9);
        TypedValue ripple = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true))
            row.setForeground(activity.getDrawable(ripple.resourceId));

        ImageView icon = new ImageView(activity);
        int drawableId = activity.getResources().getIdentifier("ic_actionsheet_download", "drawable", activity.getPackageName());
        if (drawableId != 0) {
            Drawable image = activity.getDrawable(drawableId);
            if (image != null) {
                image = image.mutate();
                image.setTint(color);
                icon.setImageDrawable(image);
            }
        }
        row.addView(icon, new LinearLayout.LayoutParams(Math.round(24 * d), Math.round(24 * d)));

        TextView label = new TextView(activity);
        label.setText(MornyeText.get(activity, "row"));
        label.setTextColor(color);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1f);
        labelParams.setMarginStart(Math.round(16 * d));
        row.addView(label, labelParams);
        row.setOnClickListener(v -> action.run());
        matchNativeRow(root, row, icon, label);
        return row;
    }

    /** Đợi danh sách lệnh dựng xong rồi sao y kích thước, vị trí và font của một dòng thật. */
    private static void matchNativeRow(View root, LinearLayout row, ImageView icon, TextView label) {
        int listId = id(root.getContext(), "action_sheet_list");
        View found = listId == 0 ? null : root.findViewById(listId);
        if (!(found instanceof ViewGroup)) return;
        ViewGroup list = (ViewGroup) found;
        row.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private boolean styled;

            @Override public boolean onPreDraw() {
                if (!styled) {
                    styled = copyStyle(list, row, icon, label);
                    return !styled;
                }
                row.getViewTreeObserver().removeOnPreDrawListener(this);
                closeGap(list, row);
                return true;
            }
        });
    }

    private static boolean copyStyle(ViewGroup list, LinearLayout row, ImageView icon, TextView label) {
        float d = row.getResources().getDisplayMetrics().density;
        for (int i = list.getChildCount() - 1; i >= 0; i--) {
            View item = list.getChildAt(i);
            List<View> images = new ArrayList<>(), texts = new ArrayList<>();
            collect(item, images, texts);
            // Dòng lệnh có đúng một icon nhỏ và một dòng chữ; phần đầu menu có ảnh bìa lớn nên bị loại.
            if (images.size() != 1 || texts.size() != 1 || images.get(0).getWidth() > 48 * d
                    || item.getHeight() == 0) continue;
            ImageView sourceIcon = (ImageView) images.get(0);
            TextView sourceText = (TextView) texts.get(0);
            int[] base = new int[2], at = new int[2], text = new int[2];
            item.getLocationInWindow(base);
            sourceIcon.getLocationInWindow(at);
            sourceText.getLocationInWindow(text);
            int iconLeft = at[0] - base[0];
            int textLeft = text[0] - base[0] + sourceText.getCompoundPaddingLeft();

            row.setPadding(0, 0, 0, 0);
            row.setMinimumHeight(0);
            row.getLayoutParams().height = item.getHeight();

            LinearLayout.LayoutParams iconParams =
                    new LinearLayout.LayoutParams(sourceIcon.getWidth(), sourceIcon.getHeight());
            iconParams.setMarginStart(iconLeft);
            icon.setLayoutParams(iconParams);
            icon.setScaleType(sourceIcon.getScaleType());
            icon.setPadding(sourceIcon.getPaddingLeft(), sourceIcon.getPaddingTop(),
                    sourceIcon.getPaddingRight(), sourceIcon.getPaddingBottom());

            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1f);
            labelParams.setMarginStart(Math.max(0, textLeft - iconLeft - sourceIcon.getWidth()));
            label.setLayoutParams(labelParams);
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, sourceText.getTextSize());
            label.setTypeface(sourceText.getTypeface());
            label.setLetterSpacing(sourceText.getLetterSpacing());
            label.setIncludeFontPadding(sourceText.getIncludeFontPadding());
            label.setTextColor(sourceText.getCurrentTextColor());
            if (icon.getDrawable() != null) icon.getDrawable().setTint(sourceText.getCurrentTextColor());
            return true;
        }
        return false;
    }

    // Khoảng trống thừa giữa lệnh cuối và dòng mới: kéo nội dung phía trên xuống sát lại.
    private static void closeGap(ViewGroup list, View row) {
        int count = list.getChildCount();
        if (count == 0 || list.canScrollVertically(1)) return;
        int[] last = new int[2], mine = new int[2];
        View item = list.getChildAt(count - 1);
        item.getLocationInWindow(last);
        row.getLocationInWindow(mine);
        int gap = mine[1] - last[1] - item.getHeight();
        if (gap <= 0 || gap >= row.getHeight()) return;
        ((LinearLayout.LayoutParams) row.getLayoutParams()).topMargin = -gap;
        row.requestLayout();
    }

    private static void collect(View view, List<View> images, List<View> texts) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view instanceof ImageView) images.add(view);
        else if (view instanceof TextView) {
            if (((TextView) view).getText().length() > 0) texts.add(view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), images, texts);
        }
    }

    private static int textColor(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true)) {
            if (value.resourceId != 0) return context.getColor(value.resourceId);
            return value.data;
        }
        return 0xFFFFFFFF;
    }

    // ---- Nút tải xuống ở trang album ----

    private static void attach(Activity activity) {
        Window window = activity.getWindow();
        if (window == null || !ATTACHED.add(window)) return;
        Window.Callback original = window.getCallback();
        if (original == null) return;
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getName().equals("dispatchTouchEvent") && args != null && args.length == 1
                    && args[0] instanceof MotionEvent && onTouch(activity, original, (MotionEvent) args[0])) {
                return true;
            }
            try {
                return method.invoke(original, args);
            } catch (InvocationTargetException error) {
                throw error.getCause();
            }
        };
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
            Window.Callback.class.getClassLoader(), new Class[] {Window.Callback.class}, handler));
    }

    /** true nghĩa là cú chạm được nuốt: nhấn nút tải xuống ở trang album thì hiện bảng chọn thay vì tải ngay. */
    private static boolean onTouch(Activity activity, Window.Callback original, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                armed = new WeakReference<>(null);
                View decor = activity.getWindow().getDecorView();
                View button = viewAt(decor, id(activity, "button_action"), event.getRawX(), event.getRawY());
                if (button == null)
                    button = viewAt(decor, id(activity, "state_download"), event.getRawX(), event.getRawY());
                if (button != null && button.isShown() && isDownload(activity, button)) {
                    armed = new WeakReference<>(button);
                    downX = event.getX();
                    downY = event.getY();
                }
                return false;
            }
            case MotionEvent.ACTION_MOVE: {
                float slop = ViewConfiguration.get(activity).getScaledTouchSlop();
                if (armed.get() != null && Math.hypot(event.getX() - downX, event.getY() - downY) > slop)
                    armed = new WeakReference<>(null);
                return false;
            }
            case MotionEvent.ACTION_UP: {
                View button = armed.get();
                armed = new WeakReference<>(null);
                if (button == null || !button.isShown()) return false;
                String query = enabled(activity) ? albumQuery(activity) : null;
                if (query == null) return false;
                // Báo cho app biết cú chạm đã bị huỷ, để nó không tải xuống ngay.
                MotionEvent cancel = MotionEvent.obtain(event);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                original.dispatchTouchEvent(cancel);
                cancel.recycle();
                button.post(() -> chooser(activity, button, query));
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                armed = new WeakReference<>(null);
                return false;
            default:
                return false;
        }
    }

    private static void chooser(Activity activity, View button, String query) {
        showDialog(activity, null,
            new String[] {MornyeText.get(activity, "apple"), MornyeText.get(activity, "row")},
            new Runnable[] {button::performClick, () -> openSearch(activity, query)}, false, null);
    }

    /**
     * Nút thứ ba ở đầu trang (button_action) lúc thì là tải xuống, lúc thì là thêm vào thư viện hay thao tác khác,
     * nên chỉ chặn khi mô tả của nó đúng là mô tả tải xuống theo ngôn ngữ của app. Nút state_download thì
     * dùng chung cho cả thêm vào thư viện nên cũng kiểm tra như vậy.
     */
    private static boolean isDownload(Activity activity, View button) {
        CharSequence description = button.getContentDescription();
        if (description == null || description.length() == 0) {
            int iconId = id(activity, "button_icon");
            View icon = iconId == 0 ? null : button.findViewById(iconId);
            description = icon == null ? null : icon.getContentDescription();
        }
        if (description == null) return false;
        String shown = description.toString().trim();
        for (String name : new String[] {"ax_album_download_album_content_description",
                "ax_playlist_download_playlist_content_description", "download"}) {
            int stringId = activity.getResources().getIdentifier(name, "string", activity.getPackageName());
            if (stringId != 0 && shown.equalsIgnoreCase(activity.getString(stringId).trim())) return true;
        }
        return false;
    }

    private static String albumQuery(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        String title = shownText(decor, id(activity, "collection_header_title"));
        String artist = shownText(decor, id(activity, "collection_header_artist"));
        if (title == null) return null;
        // "Tên album - Single" hay "- EP" chỉ làm kết quả tìm kiếm kém đi.
        title = title.replaceAll("(?i)\\s+-\\s+(single|ep)\\s*$", "").trim();
        return join(title, artist);
    }

    private static String shownText(View decor, int id) {
        if (id == 0) return null;
        View view = decor.findViewById(id);
        if (!(view instanceof TextView) || !view.isShown()) return null;
        String text = ((TextView) view).getText().toString().trim();
        return text.isEmpty() ? null : text;
    }

    // ---- Dựng truy vấn và mở Mornye ----

    private static String songQuery(Object item) {
        if (item == null) return null;
        String title = call(item, "getTitle");
        String artist = call(item, "getArtistName");
        if (artist == null) artist = call(item, "getSubtitle");
        if (title == null) return null;
        return join(title.trim(), artist);
    }

    private static String call(Object target, String name) {
        try {
            Method method = target.getClass().getMethod(name);
            Object value = method.invoke(target);
            String text = value == null ? null : value.toString().trim();
            return text == null || text.isEmpty() ? null : text;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String join(String title, String artist) {
        String query = artist == null ? title : title + " " + artist;
        // Mornye từ chối chuỗi có ký tự điều khiển, "://" hoặc dài quá 512 ký tự.
        query = query.replaceAll("\\p{Cntrl}", " ").replace("://", " ").replaceAll("\\s+", " ").trim();
        if (query.length() > 512) query = query.substring(0, 512);
        return query.length() < 2 ? null : query;
    }

    private static void openSearch(Activity context, String query) {
        Uri uri = new Uri.Builder().scheme("mornye").authority("search")
            .appendQueryParameter("q", query).build();
        Intent intent = new Intent(Intent.ACTION_VIEW, uri).setPackage(MORNYE_PACKAGE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException error) {
            promptInstall(context);
        }
    }

    /** Chưa cài Mornye: hỏi có muốn cài không, giống kiểu hộp thoại của Apple Music. */
    private static void promptInstall(Activity activity) {
        showDialog(activity, MornyeText.get(activity, "missing"),
            new String[] {MornyeText.get(activity, "install"), MornyeText.get(activity, "cancel")},
            // Nút cài đặt màu đỏ như các nút hành động trong hộp thoại của Apple Music.
            new Runnable[] {() -> openWebsite(activity), null}, true,
            new int[] {systemDark() ? 0xFFFF453A : 0xFFFF3B30, 0});
    }

    private static void openWebsite(Activity activity) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://mornye.com/"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException ignored) {
            // Không có trình duyệt thì không còn cách nào khác.
        }
    }

    // ---- Hộp thoại theo thiết kế của Apple Music ----

    /**
     * Thẻ bo góc nền tối (hoặc sáng theo giao diện), chữ thông báo màu xám, các nút chữ in hoa căn phải
     * xếp dọc bằng màu nhấn của app. `message` null thì chỉ có các nút.
     */
    private static void showDialog(Activity activity, String message, String[] labels, Runnable[] actions,
                                   boolean system, int[] colors) {
        float d = activity.getResources().getDisplayMetrics().density;
        // system = true: sáng/tối theo cài đặt của hệ thống (không theo giao diện riêng của app),
        // và từ Android 12 lấy luôn màu động Material You của hệ thống.
        android.content.res.Configuration config = system
            ? android.content.res.Resources.getSystem().getConfiguration()
            : activity.getResources().getConfiguration();
        boolean dark = (config.uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
            == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int surface = dark ? 0xFF1C1C1E : 0xFFF9F9F9;
        int gray = dark ? 0xFF9A9AA0 : 0xFF6C6C70;
        int accent = accentColor(activity);
        if (system && android.os.Build.VERSION.SDK_INT >= 31) {
            surface = activity.getColor(dark ? android.R.color.system_neutral1_800 : android.R.color.system_neutral1_100);
            gray = activity.getColor(dark ? android.R.color.system_neutral2_200 : android.R.color.system_neutral2_700);
        }
        // Cùng font với chữ của app (Apple Music dùng font riêng), nút dùng nét vừa như hộp thoại gốc.
        Typeface regular = appTypeface(activity);
        Typeface medium = Typeface.create(regular, 500, false);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(14 * d);
        card.setBackground(shape);
        card.setPadding(Math.round(27 * d), Math.round(28 * d), Math.round(24 * d), Math.round(10 * d));

        if (message != null) {
            TextView text = new TextView(activity);
            text.setText(message);
            text.setTextColor(gray);
            text.setTypeface(regular);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            text.setLineSpacing(0, 1.15f);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(-1, -2);
            textParams.bottomMargin = Math.round(12 * d);
            card.addView(text, textParams);
        }
        for (int i = 0; i < labels.length; i++) {
            Runnable action = actions[i];
            TextView button = new TextView(activity);
            button.setText(labels[i]);
            button.setAllCaps(true);
            button.setTextColor(colors != null && colors[i] != 0 ? colors[i] : accent);
            button.setTypeface(medium);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            button.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            button.setMinHeight(Math.round(44 * d));
            button.setPadding(Math.round(8 * d), Math.round(8 * d), Math.round(8 * d), Math.round(8 * d));
            button.setOnClickListener(v -> {
                dialog.dismiss();
                if (action != null) action.run();
            });
            card.addView(button, new LinearLayout.LayoutParams(-1, -2));
        }
        dialog.setContentView(card);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            int screen = activity.getResources().getDisplayMetrics().widthPixels;
            window.setLayout(Math.min(Math.round(screen * 0.78f), Math.round(400 * d)), ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setDimAmount(0.6f);
        }
        dialog.show();
    }

    private static boolean systemDark() {
        return (android.content.res.Resources.getSystem().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private static Typeface appTypeface;

    /** Font đang dùng trong app: lấy từ một TextView đang hiển thị có font riêng. */
    private static Typeface appTypeface(Activity activity) {
        if (appTypeface != null) return appTypeface;
        Typeface found = findTypeface(activity.getWindow().getDecorView());
        appTypeface = found != null ? found : Typeface.DEFAULT;
        return appTypeface;
    }

    private static Typeface findTypeface(View view) {
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            Typeface face = text.getTypeface();
            if (text.getVisibility() == View.VISIBLE && text.getText().length() > 0 && face != null
                    && face != Typeface.DEFAULT && face != Typeface.DEFAULT_BOLD
                    && face != Typeface.SANS_SERIF && face != Typeface.SERIF && face != Typeface.MONOSPACE) {
                return face;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Typeface face = findTypeface(group.getChildAt(i));
                if (face != null) return face;
            }
        }
        return null;
    }

    private static int accentColor(Activity activity) {
        TypedValue value = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.colorAccent, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT
                && (value.data >>> 24) != 0) return value.data;
        return 0xFFEF7100;
    }

    // ---- Tiện ích view ----

    // Tìm view mang đúng id nằm dưới ngón tay. Không dò "view trên cùng" vì một lớp phủ trong suốt
    // toàn màn hình sẽ che mất nút.
    private static View viewAt(View view, int id, float x, float y) {
        if (id == 0 || view.getVisibility() != View.VISIBLE) return null;
        if (view.getId() == id) {
            int[] at = new int[2];
            view.getLocationOnScreen(at);
            if (view.isShown() && x >= at[0] && x < at[0] + view.getWidth()
                    && y >= at[1] && y < at[1] + view.getHeight()) return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View found = viewAt(group.getChildAt(i), id, x, y);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int id(Context context, String name) {
        Integer cached = IDS.get(name);
        if (cached == null) {
            cached = context.getResources().getIdentifier(name, "id", context.getPackageName());
            if (cached != 0) IDS.put(name, cached);
        }
        return cached;
    }

    /** Chữ theo ngôn ngữ của máy: Việt, Anh, Nhật, Hàn, Trung giản thể và phồn thể. */
    static final class MornyeText {
        static String get(Context context, String key) {
            Locale locale = context.getResources().getConfiguration().getLocales().get(0);
            int i;
            switch (locale.getLanguage()) {
                case "vi": i = 0; break;
                case "ja": i = 2; break;
                case "ko": i = 3; break;
                case "zh":
                    boolean traditional = "Hant".equals(locale.getScript()) || "TW".equals(locale.getCountry())
                        || "HK".equals(locale.getCountry());
                    i = traditional ? 5 : 4;
                    break;
                default: i = 1;
            }
            String[] texts;
            switch (key) {
                case "row":
                    texts = new String[] {"Tải xuống qua Mornye", "Download via Mornye", "Mornyeでダウンロード",
                        "Mornye로 다운로드", "通过 Mornye 下载", "透過 Mornye 下載"};
                    break;
                case "starting":
                    texts = new String[] {"Đang khởi chạy Mornye", "Starting Mornye", "Mornyeを起動しています", "Mornye를 시작하는 중", "正在启动 Mornye", "正在啟動 Mornye"};
                    break;
                case "installed":
                    texts = new String[] {"Mornye đã được cài đặt", "Mornye is installed", "Mornyeはインストール済みです", "Mornye가 설치되어 있습니다", "已安装 Mornye", "已安裝 Mornye"};
                    break;
                case "enable":
                    texts = new String[] {"Bật tải xuống qua Mornye", "Download via Mornye", "Mornyeでのダウンロード", "Mornye로 다운로드", "通过 Mornye 下载", "透過 Mornye 下載"};
                    break;
                case "tip":
                    texts = new String[] {
                        "Để thao tác thuận tiện hơn, bạn nên chỉnh cài đặt trong ứng dụng Mornye trước như sau: Settings -> Download -> Default Search Tab -> Tracks.\n"
                            + "Việc xóa ứng dụng khỏi danh sách Gần đây có thể khiến tính năng này hoạt động không ổn định. Vì vậy, hãy để Mornye chạy cùng Apple Music để quy trình luôn ổn định.",
                        "For the better workflow, you should adjust the settings in the Mornye app first as follows: Settings -> Download -> Default Search Tab -> Tracks.\n"
                            + "Removing the app from Recents may cause this feature to malfunction. Therefore, please keep Mornye running alongside Apple Music to ensure a stable workflow.",
                        "よりスムーズに使うため、先にMornyeアプリで次のように設定してください：Settings -> Download -> Default Search Tab -> Tracks。\n"
                            + "アプリを最近使用したアプリから削除すると、この機能が正常に動作しなくなる場合があります。安定して使うため、Apple MusicとあわせてMornyeを実行したままにしてください。",
                        "더 편리하게 사용하려면 먼저 Mornye 앱에서 다음과 같이 설정하세요: Settings -> Download -> Default Search Tab -> Tracks.\n"
                            + "최근 앱에서 앱을 제거하면 이 기능이 제대로 작동하지 않을 수 있습니다. 안정적으로 사용하려면 Apple Music과 함께 Mornye를 계속 실행해 두세요.",
                        "为了获得更好的使用体验，请先在 Mornye 应用中按以下路径设置：Settings -> Download -> Default Search Tab -> Tracks。\n"
                            + "从最近任务中移除应用可能导致此功能无法正常工作。因此，请让 Mornye 与 Apple Music 一同保持运行，以确保流程稳定。",
                        "為了獲得更好的使用體驗，請先在 Mornye 應用程式中依以下路徑設定：Settings -> Download -> Default Search Tab -> Tracks。\n"
                            + "從最近工作中移除應用程式可能導致此功能無法正常運作。因此，請讓 Mornye 與 Apple Music 一同保持執行，以確保流程穩定。"};
                    break;
                case "launched":
                    texts = new String[] {"Khởi chạy Mornye thành công", "Mornye launched successfully", "Mornyeを起動しました",
                        "Mornye를 실행했습니다", "Mornye 启动成功", "Mornye 啟動成功"};
                    break;
                case "check":
                    texts = new String[] {"Kiểm tra Mornye", "Check Mornye", "Mornyeを確認", "Mornye 확인", "检查 Mornye", "檢查 Mornye"};
                    break;
                case "apple":
                    texts = new String[] {"Tải xuống vào Apple Music", "Download to Apple Music", "Apple Musicにダウンロード",
                        "Apple Music에 다운로드", "下载到 Apple Music", "下載到 Apple Music"};
                    break;
                case "missing":
                    texts = new String[] {
                        "Bạn đang chưa cài đặt ứng dụng Mornye để thực hiện thao tác này, bạn muốn cài đặt nó bây giờ không?",
                        "You don't have the Mornye app installed to do this. Do you want to install it now?",
                        "この操作にはMornyeアプリが必要ですが、まだインストールされていません。今すぐインストールしますか？",
                        "이 작업을 하려면 Mornye 앱이 필요하지만 아직 설치되어 있지 않습니다. 지금 설치하시겠습니까?",
                        "您尚未安装 Mornye 应用，无法执行此操作。要现在安装吗？",
                        "您尚未安裝 Mornye 應用程式，無法執行此操作。要現在安裝嗎？"};
                    break;
                case "warm":
                    texts = new String[] {"Mornye chạy ngầm cùng Apple Music", "Run Mornye with Apple Music",
                        "Apple Musicと一緒にMornyeを起動", "Apple Music과 함께 Mornye 실행",
                        "随 Apple Music 启动 Mornye", "隨 Apple Music 啟動 Mornye"};
                    break;
                case "warm_d":
                    texts = new String[] {"Mỗi lần mở Apple Music, Mornye được mở sẵn trong nền (màn hình Mornye sẽ lóe lên một thoáng)",
                        "Mornye opens in the background each time Apple Music starts (its screen flashes briefly)",
                        "Apple Musicを開くたびにMornyeをバックグラウンドで起動します（画面が一瞬表示されます）",
                        "Apple Music을 열 때마다 Mornye를 백그라운드에서 실행합니다(화면이 잠깐 나타납니다)",
                        "每次打开 Apple Music 都会在后台启动 Mornye（其界面会短暂闪现）",
                        "每次開啟 Apple Music 都會在背景啟動 Mornye（其介面會短暫閃現）"};
                    break;
                case "install":
                    texts = new String[] {"Cài đặt Mornye", "Install Mornye", "Mornyeをインストール",
                        "Mornye 설치", "安装 Mornye", "安裝 Mornye"};
                    break;
                default:
                    texts = new String[] {"Cancel", "Cancel", "キャンセル", "취소", "取消", "取消"};
            }
            return texts[i];
        }
    }
}
