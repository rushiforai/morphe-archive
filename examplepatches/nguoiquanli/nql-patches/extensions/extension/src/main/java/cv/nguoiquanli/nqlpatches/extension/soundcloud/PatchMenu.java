package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public final class PatchMenu {
    private PatchMenu() {}
    private static final String LIB = "library", SET = "settings", NAV = "nav";
    private static final String TRANSFER = "playlist_import_banner_mini_title";
    private static final String HISTORY = "collections_play_history_header";
    private static final String RECENT = "collections_recently_played_header";
    private static final Map<String,String> library = new LinkedHashMap<>();
    private static final Map<String,String> settings = new LinkedHashMap<>();
    private static final Map<String,String> tabs = new LinkedHashMap<>();
    private static final Set<View> bars = Collections.newSetFromMap(new WeakHashMap<>());
    private static SharedPreferences prefs;
    private static String locale;
    private static boolean night;

    // Each selected bytecode patch enables its own capability in the merged extension.
    public static boolean hasCast() { return false; }
    public static boolean hasInbox() { return false; }
    public static boolean hasNotifications() { return false; }
    public static boolean hasGlass() { return false; }
    public static boolean hasVisualizer() { return false; }
    public static boolean hasTheme() { return false; }
    public static boolean hasHome() { return false; }
    public static boolean hasMotion() { return false; }
    private static final String PLAYER = "player_actions";
    public static boolean hasPlayerMenu() { return false; }
    public static boolean hasLibrary() { return false; }
    public static boolean hasSettings() { return false; }
    public static boolean hasTabs() { return false; }
    public static String keysSettings() { return ""; }
    public static String keysLibrary() { return ""; }

    private static String tr(String en, String vi) { return "vi".equals(locale) ? vi : en; }
    private static String title() { return tr("NQL Patches Options", "Tùy chỉnh bản vá"); }
    private static int dp(Context c, int n) { return Math.round(c.getResources().getDisplayMetrics().density * n); }
    private static int id(Context c, String type, String key) {
        return c.getResources().getIdentifier(key, type, c.getPackageName());
    }
    private static String label(Context c, String key, String fallback) {
        int res = id(c, "string", key);
        return res == 0 ? fallback : c.getString(res);
    }
    private static void load(Context c, Map<String,String> map, String csv) {
        for (String key : csv.split(",")) if (!key.isEmpty()) {
            String value = label(c, key, null);
            if (value != null && !value.isEmpty()) map.put(key, value);
        }
    }
    private static void init(Context c) {
        Configuration config = c.getResources().getConfiguration();
        night = (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        android.util.TypedValue bg = new android.util.TypedValue();
        if (c.getTheme().resolveAttribute(android.R.attr.colorBackground, bg, true)
                && bg.type >= 28 && bg.type <= 31) night = Color.red(bg.data) < 128;
        if (prefs == null) prefs = c.getSharedPreferences("nql_soundcloud", 0);
        String language = config.getLocales().get(0).getLanguage();
        if (language.equals(locale)) return;
        locale = language;
        library.clear();
        settings.clear();
        if (hasSettings()) load(c, settings, keysSettings());
        if (hasLibrary()) {
            load(c, library, keysLibrary());
            load(c, library, TRANSFER + "," + HISTORY);
            if (id(c,"id","library_header_albums")==0) load(c,library,RECENT);
        }
    }
    private static boolean enabled(String key) {
        return prefs != null && prefs.getBoolean(key, true);
    }
    private static Set<String> hidden(String group) {
        return prefs == null ? Collections.emptySet() : prefs.getStringSet(group, Collections.emptySet());
    }
    public static boolean hideSubscription() { return hasSettings() && hidden(SET).contains("more_subscription"); }
    public static boolean hideTransfer() { return hasLibrary() && hidden(LIB).contains(TRANSFER); }
    public static boolean hideHistory() { return hasLibrary() && hidden(LIB).contains(HISTORY); }
    public static boolean hideRecent() { return hasLibrary() && hidden(LIB).contains(RECENT); }

    // The same ActionListItem composable is used in unrelated screens.
    public static boolean hideRow(String text) {
        if (text == null || prefs == null || (!hasSettings() && !hasLibrary())) return false;
        boolean inSettings = settings.containsValue(text), inLibrary = library.containsValue(text);
        if (!inSettings && !inLibrary) return false;
        if (hidden(SET).isEmpty() && hidden(LIB).isEmpty()) return false;
        for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            String owner = frame.getClassName();
            if (inSettings && owner.startsWith("com.soundcloud.android.settings.main.SettingsScreenKt"))
                return matches(settings, SET, text);
            if (inLibrary && owner.startsWith("com.soundcloud.android.features.library.LibraryLinksKt"))
                return matches(library, LIB, text);
        }
        return false;
    }
    private static boolean matches(Map<String,String> catalog, String group, String value) {
        for (String key : hidden(group)) if (value.equals(catalog.get(key))) return true;
        return false;
    }

    private static int background() {
        return night && hasTheme() ? prefs.getInt("dark",0xff171717) : night ? 0xff171717 : Color.WHITE;
    }
    private static int ink() { return night ? Color.WHITE : 0xff161616; }
    private static TextView row(Context c, String text) {
        TextView v = new TextView(c);
        v.setText(text);
        v.setTextColor(ink());
        v.setTextSize(16);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setMinHeight(dp(c,56));
        v.setPaddingRelative(dp(c,20),dp(c,10),dp(c,20),dp(c,10));
        v.setBackground(press());
        return v;
    }
    public static View wrap(View original) {
        if (original == null) return null;
        Context c = original.getContext();
        init(c);
        LinearLayout group = new LinearLayout(c);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setBackgroundColor(background());
        TextView entry = row(c, title());
        entry.setPaddingRelative(dp(c,16),0,dp(c,16),0);
        entry.setTypeface(Typeface.DEFAULT_BOLD);
        int height = id(c,"dimen","placeholder_52");
        entry.setMinHeight(height == 0 ? dp(c,52) : c.getResources().getDimensionPixelSize(height));
        int icon = id(c,"drawable","ic_actions_chevron_right");
        Drawable chevron = icon == 0 ? null : c.getDrawable(icon);
        if (chevron == null) chevron = arrow(c,false);
        else chevron.mutate().setTint(ink());
        entry.setCompoundDrawablesRelativeWithIntrinsicBounds(null,null,chevron,null);
        entry.setOnClickListener(v -> c.startActivity(new Intent(c, OptionsActivity.class)
                .putExtra("language",locale).putExtra("night",night)));
        group.addView(entry, -1, -2);
        // Leave the collapsing app bar in its CoordinatorLayout. Only wrap its scrolling content.
        if (original instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup)original;
            for (int i=0;i<parent.getChildCount();i++) {
                View content = parent.getChildAt(i);
                if (!content.getClass().getName().endsWith(".ComposeView")) continue;
                ViewGroup.LayoutParams params = content.getLayoutParams();
                parent.removeViewAt(i);
                group.addView(content,new LinearLayout.LayoutParams(-1,0,1));
                parent.addView(group,i,params);
                return original;
            }
        }
        group.addView(original, new LinearLayout.LayoutParams(-1,0,1));
        return group;
    }
    private static AlertDialog.Builder dialog(Context c, String heading) {
        return new AlertDialog.Builder(c, night ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert).setTitle(heading);
    }
    private static AlertDialog show(AlertDialog.Builder builder) {
        AlertDialog d = builder.show();
        GradientDrawable card = new GradientDrawable();
        card.setColor(background());
        card.setCornerRadius(dp(d.getContext(),20));
        d.getWindow().setBackgroundDrawable(card);
        if (d.getListView() != null) d.getListView().setSelector(press());
        for (int i : new int[]{-1,-2,-3}) d.getButton(i).setTextColor(night ? 0xffff8547 : 0xffbf4000);
        return d;
    }
    private static void restart(Context c) {
        show(dialog(c,tr("Restart SoundCloud?", "Khởi động lại SoundCloud?"))
                .setMessage(tr("Restart to apply your changes. Playback will stop.",
                        "Khởi động lại để áp dụng thay đổi. Nhạc đang phát sẽ dừng."))
                .setNegativeButton(tr("Later","Để sau"),null)
                .setPositiveButton(tr("Restart","Khởi động lại"), (d,i) -> {
                    Intent launch = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
                    if (launch != null && launch.getComponent() != null)
                        c.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
                }));
    }
    private static void toggle(LinearLayout list, String key, String text) {
        Context c = list.getContext();
        Switch s = new Switch(c);
        s.setBackground(press());
        s.setText(text);
        s.setTextColor(ink());
        s.setTextSize(16);
        s.setPadding(dp(c,20),dp(c,14),dp(c,20),dp(c,14));
        s.setSwitchPadding(dp(c,12));
        s.setChecked(enabled(key));
        s.setThumbTintList(new android.content.res.ColorStateList(
            new int[][]{{android.R.attr.state_checked},{}},new int[]{0xffff5500,0xff999999}));
        s.setOnCheckedChangeListener((button,on) -> {
            prefs.edit().putBoolean(key,on).apply();
            restart(c);
        });
        list.addView(s,-1,-2);
    }
    private static void picker(LinearLayout list, String key, String heading, Map<String,String> map) {
        Context c = list.getContext();
        TextView button = row(c, heading);
        button.setOnClickListener(v -> {
            ArrayList<String> keys = new ArrayList<>(map.keySet());
            if (keys.isEmpty()) {
                Toast.makeText(c,tr("Open the tab first","Hãy mở thẻ trước"),Toast.LENGTH_SHORT).show();
                return;
            }
            String[] labels = new String[keys.size()];
            boolean[] selected = new boolean[keys.size()];
            Set<String> before = hidden(key);
            for (int i=0; i<keys.size(); i++) {
                labels[i] = map.get(keys.get(i));
                selected[i] = before.contains(keys.get(i));
            }
            show(dialog(c,heading).setMultiChoiceItems(labels,selected,(d,i,on) -> selected[i]=on)
                    .setNegativeButton(android.R.string.cancel,null)
                    .setPositiveButton(tr("Save","Lưu"),(d,i) -> {
                        Set<String> result = new HashSet<>(before);
                        for (int j=0; j<keys.size(); j++) {
                            if (selected[j]) result.add(keys.get(j)); else result.remove(keys.get(j));
                        }
                        if (result.equals(before)) return;
                        prefs.edit().putStringSet(key,result).apply();
                        restart(c);
                    }));
        });
        list.addView(button,-1,-2);
    }
    private static Drawable arrow(Context c, boolean back) {
        int size = dp(c,24);
        Bitmap image = Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.scale(size/24f,size/24f);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(ink());
        paint.setStrokeWidth(back ? 2f : 1.5f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        if (back) {
            canvas.drawLine(4,12,20,12,paint);
            canvas.drawLine(4,12,11,5,paint);
            canvas.drawLine(4,12,11,19,paint);
        } else {
            canvas.drawLine(10,6,16,12,paint);
            canvas.drawLine(16,12,10,18,paint);
        }
        return new BitmapDrawable(c.getResources(),image);
    }

    public static final class OptionsActivity extends Activity {
        @Override protected void onCreate(android.os.Bundle state) {
            super.onCreate(state);
            String language = getIntent().getStringExtra("language");
            Context c = this;
            if (language != null) {
                Configuration config = new Configuration(getResources().getConfiguration());
                config.setLocale(Locale.forLanguageTag(language));
                c = new ContextThemeWrapper(this, android.R.style.Theme_Material_NoActionBar);
                ((ContextThemeWrapper)c).applyOverrideConfiguration(config);
            }
            init(c);
            night = getIntent().getBooleanExtra("night",true);
            setTitle(title());
            LinearLayout screen = new LinearLayout(c);
            screen.setOrientation(LinearLayout.VERTICAL);
            screen.setBackgroundColor(background());
            screen.setFitsSystemWindows(true);
            Toolbar toolbar = new Toolbar(c);
            toolbar.setNavigationIcon(arrow(c,true));
            toolbar.setNavigationContentDescription(tr("Back","Quay lại"));
            toolbar.setNavigationOnClickListener(v -> finish());
            toolbar.setTitle(title());
            toolbar.setTitleTextColor(ink());
            screen.addView(toolbar,-1,dp(c,56));
            screen.addView(options(c),new LinearLayout.LayoutParams(-1,0,1));
            setContentView(screen);
        }
    }

    private static void editTitle(Context c, TextView row) {
        EditText field = new EditText(c);
        field.setSingleLine();
        field.setTextColor(ink());
        field.setHintTextColor(0xff888888);
        field.setHint(label(c,"tab_home",tr("Home","Trang chủ")));
        field.setText(prefs.getString("homeTitle",""));
        field.selectAll();
        AlertDialog editor = show(dialog(c,tr("Home title","Tiêu đề trang chủ"))
                .setView(field)
                .setNegativeButton(android.R.string.cancel,null)
                .setNeutralButton(tr("Default","Mặc định"),(d,i) -> saveTitle(row,""))
                .setPositiveButton(tr("Save","Lưu"),(d,i) -> saveTitle(row,field.getText().toString().trim())));
        field.requestFocus();
        editor.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
    }
    private static void saveTitle(TextView row,String value) {
        if (value.equals(prefs.getString("homeTitle",""))) return;
        prefs.edit().putString("homeTitle",value).apply();
        row.setText(titleLabel());
        restart(row.getContext());
    }
    private static String titleLabel() {
        String value = prefs.getString("homeTitle","");
        return tr("Home title","Tiêu đề trang chủ") + "\n" +
                (value.isEmpty() ? tr("Default","Mặc định") : value);
    }
    private static Map<String,String> playerOptions(Context c) {
        Map<String,String> map = new LinkedHashMap<>();
        map.put("SelectiveDownload",label(c,"menu_download_offline_patch","Offline download"));
        map.put("File",label(c,"menu_download_file_lucida","Download file"));
        map.put("Like",label(c,"menu_like","Like"));
        map.put("Repost",label(c,"menu_repost","Repost"));
        map.put("Share",label(c,"menu_share","Share"));
        map.put("Comment",label(c,"menu_open_comments","Comments"));
        map.put("AddToPlaylist",label(c,"menu_add_to_playlist","Add to playlist"));
        map.put("RemoveFromPlaylist",label(c,"menu_remove_from_this_playlist","Remove from playlist"));
        map.put("PlayFirst",label(c,"menu_play_first","Play next"));
        map.put("PlayLast",label(c,"menu_play_last","Play last"));
        map.put("PlayOnRemote",label(c,"menu_play_next_remote","Play on device"));
        map.put("Station",label(c,"menu_open_station","Station"));
        map.put("GoToAlbum",label(c,"menu_go_to_album","Go to album"));
        map.put("GoToArtistProfile",label(c,"menu_go_to_artist","Go to artist"));
        map.put("Info",label(c,"menu_open_info_track_page","Track info"));
        map.put("ShowMeLessPostsLikeThat",label(c,"menu_show_me_less_posts_like_that","Show less"));
        map.put("ReportDefault",label(c,"menu_report_abuse","Report"));
        map.put("Distribute",label(c,"menu_distribute","Distribute"));
        map.put("Edit",label(c,"menu_edit_track","Edit"));
        map.put("Insights",label(c,"menu_track_insights","Insights"));
        return map;
    }
    private static String actionKey(Object row) {
        if (row == null) return "";
        String name = row.getClass().getName();
        String prefix = "com.soundcloud.android.features.bottomsheet.track.TrackMenuItem$";
        if (!name.startsWith(prefix)) return "";
        String key = name.substring(prefix.length());
        switch (key) {
            case "SelectiveDownload": return MenuBridge.isFileRow(row) ? "File" : key;
            case "RemoveFromDownload": return "SelectiveDownload";
            case "Unlike": return "Like";
            case "Unpost": return "Repost";
            case "ReportDsa": case "ReportTrackViaForm": return "ReportDefault";
            default: return key;
        }
    }
    public static List<?> filterActions(List<?> actions) {
        Set<String> excluded = hidden(PLAYER);
        if (actions == null || excluded.isEmpty()) return actions;
        ArrayList<Object> result = new ArrayList<>(actions.size());
        Object divider = null;
        boolean changed = false;
        for (Object row : actions) {
            String key = actionKey(row);
            if ("Divider".equals(key)) {
                if (!result.isEmpty()) divider = row;
            } else if (!key.isEmpty() && excluded.contains(key)) {
                changed = true;
            } else {
                if (divider != null) result.add(divider);
                divider = null;
                result.add(row);
            }
        }
        return changed ? result : actions;
    }
    private static Drawable press() {
        return new RippleDrawable(android.content.res.ColorStateList.valueOf(
                night ? 0x26ffffff : 0x1f000000), null, new ColorDrawable(Color.WHITE));
    }
    private static void section(LinearLayout list, String text) {
        Context c = list.getContext();
        TextView heading = new TextView(c);
        heading.setText(text);
        heading.setTextColor(ink());
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setTextSize(18);
        heading.setPaddingRelative(dp(c,20),dp(c,20),dp(c,20),dp(c,6));
        list.addView(heading,-1,-2);
    }
    private static View options(Context c) {
        LinearLayout list = new LinearLayout(c);
        list.setOrientation(LinearLayout.VERTICAL);
        if (hasTheme() || hasHome() || hasGlass() || hasVisualizer())
            section(list,tr("Appearance","Giao diện"));
        if (hasTheme()) {
            TextView theme = row(c,tr("Theme","Giao diện"));
            theme.setOnClickListener(v -> palette(c));
            list.addView(theme,-1,-2);
        }
        if (hasHome()) toggle(list,"home",tr("Show Home title","Hiện tiêu đề Trang chủ"));
        if (hasHome()) {
            TextView edit = row(c,titleLabel());
            edit.setMaxLines(2);
            edit.setEllipsize(android.text.TextUtils.TruncateAt.END);
            edit.setOnClickListener(v -> editTitle(c,edit));
            list.addView(edit,-1,-2);
        }
        if (hasGlass()) toggle(list,"glass",tr("Liquid Glass tab bar","Thanh điều hướng Liquid Glass"));
        if (hasVisualizer()) toggle(list,"visualizer",tr("Miniplayer visualizer","Hiệu ứng âm thanh trình phát thu nhỏ"));
        if (hasCast() || hasInbox() || hasNotifications() || hasTabs())
            section(list,tr("Navigation and controls","Điều hướng và điều khiển"));
        if (hasCast()) toggle(list,"cast",tr("Hide Cast controls","Ẩn điều khiển truyền phát"));
        if (hasInbox()) toggle(list,"inbox",tr("Hide Inbox toolbar icon","Ẩn Hộp thư trên thanh công cụ"));
        if (hasNotifications()) toggle(list,"notifications",tr("Hide Notifications icon","Ẩn biểu tượng thông báo"));
        if (hasTabs()) picker(list,NAV,tr("Hide navigation tabs","Ẩn thẻ điều hướng"),tabs);
        if (hasPlayerMenu() || hasLibrary() || hasSettings())
            section(list,tr("Menus","Trình đơn"));
        if (hasPlayerMenu()) picker(list,PLAYER,tr("Hide player menu items","Ẩn mục trong menu trình phát"),playerOptions(c));
        if (hasLibrary()) picker(list,LIB,tr("Hide library items","Ẩn mục trong Thư viện"),library);
        if (hasSettings()) picker(list,SET,tr("Hide settings items","Ẩn mục trong Cài đặt"),settings);
        if (list.getChildCount()==0) list.addView(row(c,tr("No configurable patches installed","Chưa cài bản vá có tùy chỉnh")));
        ScrollView scroll = new ScrollView(c);
        scroll.addView(list);
        return scroll;
    }

    private static void palette(Context c) {
        String key = "dark";
        int saved = prefs.getInt(key,0);
        int[] colors = {0,0xff000000,0xff161616,0xff102030,0xff241729};
        String[] names = {tr("SoundCloud default","Mặc định SoundCloud"),"AMOLED",
                tr("Graphite","Than chì"),tr("Blue","Xanh dương"),tr("Plum","Tím mận"),
                tr("Custom","Tùy chỉnh")};
        int selected = names.length-1;
        for (int i=0;i<colors.length;i++) {
            if (colors[i]==saved) selected=i;
            if (i>0) names[i]+=String.format(Locale.ROOT,"   #%06X",colors[i]&0xffffff);
        }
        show(dialog(c,tr("Theme","Giao diện"))
            .setSingleChoiceItems(names,selected,(d,i) -> {
                d.dismiss();
                if (i<colors.length) {
                    if (saved!=colors[i]) saveColor(c,key,colors[i]);
                    return;
                }
                EditText input = new EditText(c);
                input.setSingleLine();
                input.setHint("#RRGGBB");
                input.setTextColor(ink());
                input.setHintTextColor(0xff888888);
                if (saved!=0) input.setText(String.format(Locale.ROOT,"#%06X",saved&0xffffff));
                AlertDialog custom = show(dialog(c,names[i]).setView(input)
                    .setNegativeButton(android.R.string.cancel,null).setPositiveButton(tr("Save","Lưu"),null));
                custom.getButton(-1).setOnClickListener(v -> {
                    String hex = input.getText().toString().trim();
                    if (!hex.matches("#?[a-fA-F0-9]{6}")) { input.setError("#RRGGBB"); return; }
                    int color = Color.parseColor(hex.startsWith("#") ? hex : "#"+hex);
                    if (Color.luminance(color)>0.18f) {
                        input.setError(tr("Choose a darker color","Chọn màu tối hơn"));
                        return;
                    }
                    custom.dismiss();
                    if (saved!=color) saveColor(c,key,color);
                });
            }).setNegativeButton(android.R.string.cancel,null));
    }
    private static void saveColor(Context c,String key,int value) {
        SharedPreferences.Editor edit = prefs.edit();
        if (value==0) edit.remove(key); else edit.putInt(key,value);
        edit.apply();
        if (android.os.Build.VERSION.SDK_INT >= 30)
            SurfaceColors.install(c.getApplicationContext(),value);
        restart(c);
    }

    // A single slide can look up the same toolbar and player views ten times per frame.
    // Keep only attached views from this activity, for the duration of a short burst.
    private static final android.util.SparseArray<java.lang.ref.WeakReference<View>> slideViews =
            new android.util.SparseArray<>();
    private static java.lang.ref.WeakReference<Activity> slideOwner = new java.lang.ref.WeakReference<>(null);
    private static long slideCacheUntil;

    public static View slideView(Activity activity, int id) {
        long now = android.os.SystemClock.uptimeMillis();
        if (slideOwner.get() != activity || now >= slideCacheUntil) {
            slideOwner = new java.lang.ref.WeakReference<>(activity);
            slideViews.clear();
            slideCacheUntil = now + 450;
        }
        java.lang.ref.WeakReference<View> ref = slideViews.get(id);
        View v = ref == null ? null : ref.get();
        if (v != null && v.isAttachedToWindow() && v.getId() == id) return v;
        v = activity.findViewById(id);
        if (v != null) slideViews.put(id, new java.lang.ref.WeakReference<>(v));
        return v;
    }

    private static java.lang.ref.WeakReference<Activity> layoutOwner = new java.lang.ref.WeakReference<>(null);
    private static int layoutWidth, layoutMargin, layoutHeight;
    private static long layoutTime, movingUntil;

    static boolean playerMoving() {
        return android.os.SystemClock.uptimeMillis() < movingUntil;
    }
    public static boolean reuseGeometry(Activity owner, int width, int margin, float offset) {
        long now = android.os.SystemClock.uptimeMillis();
        movingUntil = now + 110;
        int height = owner.getWindow().getDecorView().getHeight();
        boolean same = layoutOwner.get() == owner;
        boolean reuse = same && height > 0 && width > 0 && now-layoutTime < 72 &&
                width == layoutWidth && margin == layoutMargin && height == layoutHeight &&
                offset != 0f && offset != 1f && offset != -1f;
        if (!same) layoutOwner = new java.lang.ref.WeakReference<>(owner);
        layoutWidth = width;
        layoutMargin = margin;
        layoutHeight = height;
        layoutTime = now;
        return reuse;
    }

    private static long hiddenAt;
    private static boolean belowCollapsed;
    private static java.lang.ref.WeakReference<Object> lastCollapsed = new java.lang.ref.WeakReference<>(null);
    public static boolean repeatCollapsed(Object fragment, float progress) {
        if (!belowCollapsed || progress != 0f || !playerMoving()) {
            lastCollapsed.clear();
            return false;
        }
        if (lastCollapsed.get() == fragment) return true;
        lastCollapsed = new java.lang.ref.WeakReference<>(fragment);
        return false;
    }
    public static void slideAlpha(View overlay, float value) {
        float alpha = Math.max(0f, Math.min(1f, value));
        if (alpha != overlay.getAlpha()) overlay.setAlpha(alpha);
    }

    // Preserve Z ordering and clipping while omitting the moving sheet shadow.
    private static java.lang.ref.WeakReference<View> movingSheet = new java.lang.ref.WeakReference<>(null);
    private static int ambient, spot;
    private static final Runnable restore = PatchMenu::restoreShadow;
    private static void restoreShadow() {
        View v = movingSheet.get();
        movingSheet.clear();
        if (v == null || android.os.Build.VERSION.SDK_INT < 28) return;
        v.removeCallbacks(restore);
        v.setOutlineAmbientShadowColor(ambient);
        v.setOutlineSpotShadowColor(spot);
    }
    private static void suspendShadow(View v) {
        if (v == null || android.os.Build.VERSION.SDK_INT < 28 || v.getZ() <= 0) return;
        if (movingSheet.get() != v) {
            restoreShadow();
            movingSheet = new java.lang.ref.WeakReference<>(v);
            ambient = v.getOutlineAmbientShadowColor();
            spot = v.getOutlineSpotShadowColor();
            v.setOutlineAmbientShadowColor(Color.TRANSPARENT);
            v.setOutlineSpotShadowColor(Color.TRANSPARENT);
        }
        v.removeCallbacks(restore);
        v.postDelayed(restore, 160);
    }
    private static java.lang.ref.WeakReference<View> clipped = new java.lang.ref.WeakReference<>(null);
    private static Rect previousClip;
    public static void beginHide() {
        hiddenAt = android.os.SystemClock.uptimeMillis();
    }
    public static void resetHide() {
        hiddenAt = 0;
        View sheet = clipped.get();
        if (sheet != null) {
            Rect clip = sheet.getClipBounds();
            if (clip != null && clip.isEmpty()) sheet.setClipBounds(previousClip);
        }
        clipped.clear();
        previousClip = null;
    }
    static boolean hidingPlayer() {
        return hiddenAt != 0 && android.os.SystemClock.uptimeMillis()-hiddenAt < 350;
    }
    // Do not move or resize the native sheet. Mask its residual edge only while
    // descending below collapsed on a hide command, restoring any previous clip.
    public static void sheetSlide(View sheet, float offset) {
        movingUntil = android.os.SystemClock.uptimeMillis() + 96;
        belowCollapsed = offset < 0f;
        if (!belowCollapsed) lastCollapsed.clear();
        if (offset > -1f && offset < 1f && offset != 0f) suspendShadow(sheet);
        else restoreShadow();
        if (offset >= 0f) {
            if (clipped.get() == sheet) resetHide();
        } else if (hidingPlayer() && clipped.get() == null && sheet != null) {
            previousClip = sheet.getClipBounds();
            clipped = new java.lang.ref.WeakReference<>(sheet);
            sheet.setClipBounds(new Rect());
        }
    }
    public static void sheetState(int state, View sheet) {
        if (state == 5) sheetSlide(sheet,-1f);
        else if (state == 3 || state == 4 || state == 6) resetHide();
        if (state >= 3) {
            belowCollapsed = false;
            lastCollapsed.clear();
            restoreShadow();
        }
    }

    @SuppressWarnings("deprecation")
    public static void slideStatus(Window window, int color) {
        if (window.getStatusBarColor() != color)
            window.setStatusBarColor(color);
    }

    // The slider modifies the existing LayoutParams in place. Compare the last
    // submitted dimensions, not v.getLayoutParams() with itself.
    private static final Map<View, int[]> sizes = new WeakHashMap<>();
    public static void slideLayout(View v, ViewGroup.LayoutParams p) {
        if (p == null || p != v.getLayoutParams()) {
            sizes.remove(v);
            v.setLayoutParams(p);
            return;
        }
        int[] old = sizes.get(v);
        ViewGroup.MarginLayoutParams m = p instanceof ViewGroup.MarginLayoutParams
                ? (ViewGroup.MarginLayoutParams)p : null;
        int start = m == null ? 0 : m.getMarginStart();
        int end = m == null ? 0 : m.getMarginEnd();
        int top = m == null ? 0 : m.topMargin;
        int bottom = m == null ? 0 : m.bottomMargin;
        if (old == null) sizes.put(v, old = new int[6]);
        else if (old[0]==p.width && old[1]==p.height && old[2]==start && old[3]==end
                && old[4]==top && old[5]==bottom && v.isLaidOut()
                && (p.width<0 || p.width==v.getWidth()) && (p.height<0 || p.height==v.getHeight())) return;
        old[0]=p.width; old[1]=p.height; old[2]=start; old[3]=end; old[4]=top; old[5]=bottom;
        v.setLayoutParams(p);
    }

    public static void startup(Application app) {
        prefs = app.getSharedPreferences("nql_soundcloud", 0);
        if (hasTheme() && android.os.Build.VERSION.SDK_INT >= 30) {
            SurfaceColors.install(app,prefs.getInt("dark",0));
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                public void onActivityPreCreated(Activity a, android.os.Bundle b) {
                    SurfaceColors.install(a,prefs.getInt("dark",0));
                }
                public void onActivityCreated(Activity a, android.os.Bundle b) {}
                public void onActivityStarted(Activity a) {}
                public void onActivityResumed(Activity a) {}
                public void onActivityPaused(Activity a) {}
                public void onActivityStopped(Activity a) {}
                public void onActivitySaveInstanceState(Activity a, android.os.Bundle b) {}
                public void onActivityDestroyed(Activity a) {}
            });
        }
    }

    public static long surface(long original) {
        if (prefs==null || (original & 0xffffffffL)!=0) return original;
        int argb = (int)(original>>>32);
        if (Color.luminance(argb)>=0.4f) return original;
        String key = "dark";
        return ((long)prefs.getInt(key,argb))<<32;
    }
    static boolean active(String key) {
        return prefs==null || enabled(key);
    }
    public static boolean glass(View view) {
        init(view.getContext());
        return enabled("glass");
    }
    public static void bar(View v) {
        if (!bars.add(v)) return;
        init(v.getContext());
        v.post(() -> {
            if (hasTabs()) {
                scanTabs(v);
                v.addOnLayoutChangeListener((view,l,t,r,b,ol,ot,or,ob) -> scanTabs(view));
            }
            if (hasTheme() && night && prefs.contains("dark") && !(hasGlass() && enabled("glass")))
                v.setBackgroundColor(background());
        });
    }
    private static final Map<TextView, Float> titleSizes = new WeakHashMap<>();
    private static String homeCaption;
    private static final Set<TextView> scaledHome = Collections.newSetFromMap(new WeakHashMap<>());
    private static void anchorTitle(TextView title) {
        title.setPivotX(title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
                ? title.getWidth()-title.getCompoundPaddingRight() : title.getCompoundPaddingLeft());
        title.setPivotY(Math.max(0,title.getBaseline()));
    }
    private static final View.OnLayoutChangeListener titleLayout =
            (v,l,t,r,b,ol,ot,or,ob) -> anchorTitle((TextView)v);
    private static final Set<View> titleViews = Collections.newSetFromMap(new WeakHashMap<>());
    public static void titleView(View v) {
        if (!titleViews.add(v)) return;
        v.post(() -> {
            init(v.getContext());
            sizeTitles(v);
            v.addOnLayoutChangeListener((view,l,t,r,b,ol,ot,or,ob) -> sizeTitles(view));
        });
    }
    private static final Map<android.content.res.Resources, android.util.SparseArray<String>> names =
            new WeakHashMap<>();
    private static void sizeTitles(View root) {
        style(root, false);
    }
    private static void style(View v, boolean inToolbar) {
        if (v.getVisibility()!=View.VISIBLE) return;
        String key = v.getId() > 0 ? resource(v) : "";
        boolean toolbar = key.contains("toolbar") || key.contains("app_bar")
                || v instanceof Toolbar || v.getClass().getSimpleName().endsWith("Toolbar");
        boolean header = titleViews.contains(v) || key.contains("title_bar") || key.endsWith("_header") || key.equals("header") || key.contains("screen_title");
        if (v instanceof TextView && !(v instanceof EditText) && !(v instanceof Button)) {
            TextView title = (TextView)v;
            if (header || (inToolbar && !key.contains("subtitle"))
                    || key.endsWith("_toolbar_title") || key.equals("page_title")) {
                float unit = v.getResources().getDisplayMetrics().scaledDensity;
                float base = titleSizes.computeIfAbsent(title, t -> t.getTextSize());
                boolean home = (homeCaption != null && homeCaption.contentEquals(title.getText()))
                        || "Home".contentEquals(title.getText()) || "Trang chủ".contentEquals(title.getText());
                // Keep the native text metrics so the toolbar does not grow downwards.
                if (home && base > 0) {
                    if (Math.abs(title.getTextSize()-base) > .5f)
                        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, base);
                    if (scaledHome.add(title)) title.addOnLayoutChangeListener(titleLayout);
                    anchorTitle(title);
                    float zoom = 1f + 12f * unit / base;
                    title.setScaleX(zoom);
                    title.setScaleY(zoom);
                    return;
                }
                if (scaledHome.remove(title)) {
                    title.removeOnLayoutChangeListener(titleLayout);
                    title.setScaleX(1f);
                    title.setScaleY(1f);
                }
                float size = base + unit * 1.5f;
                if (Math.abs(title.getTextSize()-size) > .5f)
                    title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)v;
            for (int i=0;i<group.getChildCount();i++) style(group.getChildAt(i), toolbar || inToolbar);
        }
    }
    private static String resource(View v) {
        if (v.getId() <= 0) return "";
        android.util.SparseArray<String> cache = names.computeIfAbsent(v.getResources(), r -> new android.util.SparseArray<>());
        String name = cache.get(v.getId());
        if (name != null) return name;
        try { name = v.getResources().getResourceEntryName(v.getId()); }
        catch (android.content.res.Resources.NotFoundException e) { name = ""; }
        if (cache.size() < 2048) cache.put(v.getId(), name);
        return name;
    }
    private static String text(View v) {
        if (v instanceof TextView && ((TextView)v).length()>0) return ((TextView)v).getText().toString();
        if (v.getContentDescription()!=null) return v.getContentDescription().toString();
        if (v instanceof ViewGroup) {
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++) {
                String s=text(g.getChildAt(i));
                if(!s.isEmpty()) return s;
            }
        }
        return "";
    }
    private static void scanTabs(View bar) {
        if (!(bar instanceof ViewGroup)) return;
        // Prefer the backing Material menu so measurements exclude hidden entries.
        try {
            Object result = bar.getClass().getMethod("getMenu").invoke(bar);
            if (result instanceof Menu && ((Menu)result).size() > 1) {
                Menu items = (Menu) result;
                Map<String,String> current = new LinkedHashMap<>();
                List<MenuItem> remove = new ArrayList<>();
                for (int i=1;i<items.size();i++) {
                    MenuItem item = items.getItem(i);
                    String key;
                    try {
                        key = bar.getResources().getResourceEntryName(item.getItemId());
                    } catch (android.content.res.Resources.NotFoundException e) {
                        key = item.getItemId()==0 ? String.valueOf(item.getTitle()) : "item_"+item.getItemId();
                    }
                    if (key.contains("home")) continue;
                    CharSequence title = item.getTitle();
                    if (title==null || title.length()==0) title = item.getContentDescription();
                    if (title==null || title.length()==0) title = "+";
                    if (key.isEmpty()) key = title.toString();
                    if (current.containsKey(key)) key += "_"+title;
                    current.put(key,title.toString());
                    if (hidden(NAV).contains(key) && item.isVisible()) remove.add(item);
                }
                tabs.clear();
                tabs.putAll(current);
                for (MenuItem item : remove) item.setVisible(false);
                return;
            }
        } catch (ReflectiveOperationException ignored) {
            // Some builds rename the Menu accessor. Use the child views below.
        }
        View first=((ViewGroup)bar).getChildAt(0);
        if (!(first instanceof ViewGroup)) return;
        ViewGroup menu=(ViewGroup)first;
        if (menu.getChildCount()<2) return;
        for (int i=1;i<menu.getChildCount();i++) {
            View child=menu.getChildAt(i);
            String key=resource(child);
            String name=text(child);
            if (key.contains("home")) continue;
            if (key.isEmpty()) key=child.getId()>0 ? "item_"+child.getId() : name;
            if (key.isEmpty()) key="plus";
            tabs.put(key,name.isEmpty() ? "+" : name);
            if (hidden(NAV).contains(key) && child.getVisibility()!=View.GONE) child.setVisibility(View.GONE);
        }
    }
    public static void legacy(View header) {
        init(header.getContext());
        header.getViewTreeObserver().addOnGlobalLayoutListener(() -> trim(header));
    }
    private static void trim(View v) {
        String key=resource(v);
        String link = key.equals("library_header_likes") ? "library_preview_liked_tracks"
                : key.replace("library_header_", "library_preview_");
        if (key.startsWith("library_header_") && (hidden(LIB).contains(link) || matches(library,LIB,text(v)))) {
            if (v.getVisibility()!=View.GONE) v.setVisibility(View.GONE);
        } else if (v instanceof ViewGroup) {
            ViewGroup g=(ViewGroup)v;
            for (int i=0;i<g.getChildCount();i++) trim(g.getChildAt(i));
        }
    }
    public static void legacyTransfer(Object holder) { collapse(holder,TRANSFER); }
    public static void legacyHistory(Object holder) { collapse(holder,HISTORY); }
    private static void collapse(Object holder,String key) {
        if (holder==null || !hidden(LIB).contains(key)) return;
        for (java.lang.reflect.Field field:holder.getClass().getFields()) {
            if (field.getType()!=View.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            try {
                View item=(View)field.get(holder);
                if (item==null) continue;
                item.setVisibility(View.GONE);
                ViewGroup.LayoutParams lp=item.getLayoutParams();
                if (lp!=null) { lp.height=0; item.setLayoutParams(lp); }
                return;
            } catch (IllegalAccessException ignored) {}
        }
    }
    public static void home(View root) {
        Context c=root.getContext();
        init(c);
        if (!enabled("home")) return;
        root.post(() -> {
            View toolbar=root.findViewById(id(c,"id","toolbar_id"));
            if (toolbar==null) toolbar=root.getRootView().findViewById(id(c,"id","toolbar_id"));
            if (toolbar==null) return;
            String saved=prefs.getString("homeTitle","");
            String name=saved.isEmpty() ? label(c,"tab_home",tr("Home","Trang chủ")) : saved;
            homeCaption = name;
            View titleBar = toolbar;
            titleBar.post(() -> sizeTitles(titleBar));
            try {
                // The host Toolbar owns the title text appearance, insets and ellipsizing.
                toolbar.getClass().getMethod("setTitle",CharSequence.class).invoke(toolbar,name);
            } catch (ReflectiveOperationException ignored) {
                if (!(toolbar instanceof ViewGroup)) return;
                TextView title=row(c,name);
                title.setTextSize(20);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                ((ViewGroup)toolbar).addView(title,-2,-2);
            }
        });
    }
}
