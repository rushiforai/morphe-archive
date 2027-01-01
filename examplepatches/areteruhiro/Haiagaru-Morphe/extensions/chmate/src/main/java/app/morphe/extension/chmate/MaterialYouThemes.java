package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.*;
import android.util.AtomicFile;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/** Optional palette editor. NativeThemeSync owns the actual ChMate theme selection. */
final class MaterialYouThemes {
    static final String PALETTE = "materialYouPalette";
    static final String ENABLED = "materialYouEnabled";
    private static final String ASSET = "haiagaru-material-you.json";
    static final int DOWNLOAD_BYTES = 617;
    private static final String DOWNLOAD_URL = "https://github.com/areteruhiro/Haiagaru-Morphe/releases/download/1.89.0/haiagaru-material-you.zip";
    private static final String DOWNLOAD_SHA256 = "f0da976b401e297a8dc359cccf1b663b9a6db79fb225656339df58c76a21d84e";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static volatile String selected;
    private static volatile Boolean available;
    private static volatile boolean active;
    static boolean enabled() { return active; }
    private static Context app;
    private MaterialYouThemes() {}

    static boolean available(Context context) {
        if (available == null) {
            String version=RuntimeVersion.get(context);
            available="0.8.10.191 dev".equals(version)||"0.8.10.242 dev".equals(version);
        }
        return available;
    }

    static boolean legacyOptIn(Context context) {
        try(InputStream input=context.getAssets().open(ASSET)){return input.read()>=0;}
        catch(IOException absent){return false;}
    }

    private static boolean initialEnabled;
    static boolean initialEnabled(){return initialEnabled;}

    static String selected() { return selected; }
    static Context context() { return app; }

    static void initialize(Context context) {
        if (!available(context) || app != null) return;
        app = context.getApplicationContext();
        initialEnabled=legacyOptIn(app);
        active=FeatureSwitches.prefs(app).getBoolean(ENABLED,initialEnabled);
        FeatureSwitches.prefs(app).registerOnSharedPreferenceChangeListener(LISTENER);
        app.registerComponentCallbacks(new android.content.ComponentCallbacks() {
            public void onConfigurationChanged(android.content.res.Configuration config) {
                if (enabled()&&"wallpaper".equals(FeatureSwitches.prefs(app).getString(PALETTE, ""))) reload();
            }
            public void onLowMemory() {}
        });
        if(active)loadIcons();
        reload();
    }

    private static void loadIcons(){
        IO.execute(()->{
            MaterialYouIconPack.load(app);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(EmojiFontFallback::refreshVisibleRows);
        });
    }

    private static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER = (prefs, key) -> {
        if(key==null||ENABLED.equals(key)){
            boolean wasActive=active;
            active=prefs.getBoolean(ENABLED,initialEnabled);
            if(active&&!wasActive)loadIcons();
        }
        if (key == null || ENABLED.equals(key) || PALETTE.equals(key)) reload();
        if (key == null || key.startsWith("materialYouScreen_") || MaterialYouEditor.STYLE.equals(key)
                || MaterialYouEditor.DETAILS.equals(key) || MaterialYouEditor.LINE_CHARS.equals(key) || MaterialYouEditor.ICON.equals(key) || ENABLED.equals(key)) {
            NativeThemeSync.materialPaletteChanged();
            new android.os.Handler(android.os.Looper.getMainLooper()).post(EmojiFontFallback::refreshVisibleRows);
        }
    };

    private static void reload() {
        Context context = app;
        if (context == null) return;
        IO.execute(() -> {
            String value = FeatureSwitches.prefs(context).getString(PALETTE, "");
            try {
            if (!enabled()||value.isEmpty()) selected = null;
                else {
                    int[] colors = "wallpaper".equals(value) ? wallpaper(context) : parse(value);
                    JSONObject json = new JSONObject();
                    int background = colors[0], text = colors[1], accent = colors[2];
                    for (String key : new String[]{"windowBackgroundColor","actionBarBackgroundColor","listBackgroundColor",
                            "listPopupBackgroundColor","resHeaderBackgroundColor","editBackgroundColor","resBodyBackgroundColor",
                            "dialogBackgroundColor","progressBarBackgroundColor"}) json.put(key, background);
                    json.put("textPrimaryColor", text);
                    json.put("primaryColor", accent);
                    json.put("progressBarPrimaryColor", accent);
                    for (String prefix : new String[]{"toolbar","tabbar","titlebar","listCategory","resCategory"})
                        for (String suffix : new String[]{"LightColor","DarkColor","HighlightColor","ShadowColor","TopBorderColor","BottomBorderColor"})
                            json.put(prefix + suffix, background);
                    String filename = "haiagaru-material-" + Integer.toHexString(background) + "-"
                            + Integer.toHexString(text) + "-" + Integer.toHexString(accent)
                            + (Color.luminance(background) < .179f ? ".night.txt" : ".day.txt");
                    File target = new File(context.getFilesDir(), filename);
                    AtomicFile file = new AtomicFile(target);
                    FileOutputStream stream = file.startWrite();
                    try {
                        stream.write(json.toString().getBytes(StandardCharsets.UTF_8));
                        file.finishWrite(stream);
                    } catch (IOException failure) { file.failWrite(stream); throw failure; }
                    if (enabled()&&value.equals(FeatureSwitches.prefs(context).getString(PALETTE, ""))) {
                        selected = target.getAbsolutePath();
                        File[] obsolete = context.getFilesDir().listFiles((dir, name) ->
                                name.startsWith("haiagaru-material-") && name.endsWith(".txt"));
                        if (obsolete != null) for (File old : obsolete)
                            if (!old.equals(target) && old.lastModified() < System.currentTimeMillis() - 86400000L)
                                old.delete();
                    }
                }
                NativeThemeSync.materialPaletteChanged();
            } catch (Exception error) {
                android.util.Log.w("Haiagaru", "Material You palette could not be applied", error);
            }
        });
    }

    static int[] wallpaper(Context context) {
        boolean dark = NativeThemeSync.isNight(context.getResources().getConfiguration().uiMode);
        int bg = dark ? 0xff202124 : 0xfffaf8ff, text = dark ? 0xffeeeeee : 0xff24232a, accent = dark ? 0xffafbcff : 0xff505ca8;
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            bg = systemColor(context, dark ? "system_neutral1_900" : "system_neutral1_50", bg);
            text = systemColor(context, dark ? "system_neutral1_100" : "system_neutral1_900", text);
            accent = systemColor(context, dark ? "system_accent1_200" : "system_accent1_600", accent);
        }
        return new int[]{bg,text,accent};
    }

    private static int systemColor(Context context, String name, int fallback) {
        int resource = context.getResources().getIdentifier(name, "color", "android");
        return resource == 0 ? fallback : context.getResources().getColor(resource, null);
    }

    static int[] parse(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 3) throw new IllegalArgumentException("3色を指定してください");
        int[] colors = new int[3];
        for (int i=0;i<3;i++) {
            if (!parts[i].matches("#[0-9a-fA-F]{6}")) throw new IllegalArgumentException("色は #RRGGBB 形式です");
            colors[i] = Color.parseColor(parts[i]);
        }
        return colors;
    }

    static String hex(int color) { return String.format(Locale.ROOT,"#%06X",color & 0xFFFFFF); }
    private static String encode(int[] colors) { return hex(colors[0])+","+hex(colors[1])+","+hex(colors[2]); }
    private static File downloadedPresets(Context context) {
        return new File(context.getFilesDir(), ASSET);
    }

    static boolean presetsDownloaded(Context context) {
        return downloadedPresets(context).isFile();
    }

    static synchronized void downloadPresets(Context context) throws Exception {
        if (presetsDownloaded(context)) return;
        byte[] archive = new byte[DOWNLOAD_BYTES];
        javax.net.ssl.HttpsURLConnection connection = (javax.net.ssl.HttpsURLConnection)
                new java.net.URL(DOWNLOAD_URL).openConnection();
        try {
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            if (connection.getResponseCode() != 200) throw new IOException("テーマ素材を取得できませんでした");
            try (DataInputStream input = new DataInputStream(connection.getInputStream())) {
                input.readFully(archive);
                if (input.read() != -1) throw new IOException("テーマ素材の容量が一致しません");
            }
        } finally {
            connection.disconnect();
        }
        String hash = OptionalRuntimeAssets.hex(java.security.MessageDigest.getInstance("SHA-256").digest(archive));
        if (!DOWNLOAD_SHA256.equals(hash)) throw new IOException("テーマ素材を検証できませんでした");
        try (java.util.zip.ZipInputStream zip = new java.util.zip.ZipInputStream(new ByteArrayInputStream(archive))) {
            for (java.util.zip.ZipEntry item; (item = zip.getNextEntry()) != null;) {
                if (!"material-you/presets.json".equals(item.getName())) continue;
                AtomicFile file = new AtomicFile(downloadedPresets(context));
                FileOutputStream output = file.startWrite();
                try {
                    byte[] buffer = new byte[4096];
                    for (int count; (count = zip.read(buffer)) != -1;) output.write(buffer, 0, count);
                    file.finishWrite(output);
                } catch (IOException failure) {
                    file.failWrite(output);
                    throw failure;
                }
                return;
            }
            throw new IOException("配色データが見つかりません");
        }
    }

    private static JSONArray presets(Context context) throws Exception {
        AtomicFile downloaded = new AtomicFile(downloadedPresets(context));
        try (InputStream input = downloaded.getBaseFile().isFile() ? downloaded.openRead() : context.getAssets().open(ASSET); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096]; int n;
            while ((n = input.read(buffer)) != -1) {
                if (out.size() + n > 65536) throw new IOException("配色データが大きすぎます");
                out.write(buffer,0,n);
            }
            JSONObject json = new JSONObject(out.toString("UTF-8"));
            if (json.optInt("version") != 1) throw new IOException("非対応の配色データ");
            return json.getJSONArray("presets");
        }
    }

    static void addSettings(Activity activity, LinearLayout root) {
        if (!available(activity)) return;
        Switch enable=new LiveSettings.Toggle(activity);
        enable.setText("Material Youを使う");
        enable.setChecked(enabled());
        Context appContext = activity.getApplicationContext();
        boolean bundled = legacyOptIn(appContext);
        boolean installed = presetsDownloaded(appContext);
        enable.setEnabled(bundled || installed || enabled() || FeatureSwitches.prefs(appContext).contains(ENABLED));
        if (!bundled) {
            OptionalRuntimeAssets.addDownload(activity, root, DOWNLOAD_BYTES, installed,
                    () -> downloadPresets(appContext), () -> enable.setEnabled(true));
        }
        root.addView(enable);
        Button button = new Button(activity);
        button.setText("Material You・テーマ編集");
        button.setEnabled(enabled());
        button.setOnClickListener(v -> MaterialYouEditor.open(activity));
        root.addView(button);
        new LiveSettings(FeatureSwitches.prefs(activity),()->button.setEnabled(enabled())).toggle(enable,ENABLED);
    }

    static void choosePalette(Activity activity) {
        SharedPreferences prefs = FeatureSwitches.prefs(activity);
        ArrayList<String> names = new ArrayList<>(Arrays.asList("ChMateの現在の配色","壁紙に連動"));
        ArrayList<String> values = new ArrayList<>(Arrays.asList("","wallpaper"));
        try {
            JSONArray presets = presets(activity);
            for(int i=0;i<presets.length();i++) {
                JSONObject item=presets.getJSONObject(i);
                String value=item.getString("background")+","+item.getString("text")+","+item.getString("accent");
                parse(value); names.add(item.getString("name")); values.add(value);
            }
        } catch(Exception absent) {
            names.addAll(Arrays.asList("インディゴ","アンバー","ライト","グリーン","真っ黒"));
            values.addAll(Arrays.asList("#20212B,#F1F0F7,#A7A9FF","#211D18,#F7EFE4,#A5A158",
                    "#FAF8FF,#24232A,#5258A5","#18251E,#EAF6ED,#99D8A6","#000000,#F0F0F0,#91B8FF"));
        }
        names.add("手動で配色を編集"); values.add("custom");
        String current=prefs.getString(PALETTE,"");
        LinearLayout body=new LinearLayout(activity); body.setOrientation(LinearLayout.VERTICAL);
        TextView preview=new TextView(activity); preview.setText("見本のスレです\n>>1 返信の見本\n名前・ID・日時");
        int[] initial;
        try { initial = current.isEmpty() ? nativeColors(activity) : "wallpaper".equals(current) ? wallpaper(activity) : parse(current); }
        catch(RuntimeException invalid) { initial=wallpaper(activity); }
        preview.setTextColor(initial[1]);preview.setBackgroundColor(initial[0]);
        body.addView(preview);
        new HaiagaruDialog.Builder(activity).setTitle("Material You・テーマ編集")
                .setView(body).setSingleChoiceItems(names.toArray(new String[0]),values.indexOf(current),(dialog,index)->{
                    String value=values.get(index);
                    if ("custom".equals(value)) { dialog.dismiss(); custom(activity, prefs); }
                    else { prefs.edit().putString(PALETTE,value).apply(); dialog.dismiss(); }
                }).setNegativeButton("戻る",null).show();
    }

    static int[] colors(Context context, String selection) {
        if ("wallpaper".equals(selection)) return wallpaper(context);
        return selection.isEmpty() ? nativeColors(context) : parse(selection);
    }

    static int[] nativeColors(Context context) {
        int[] palette=NativeThemeColors.colors(context);
        return palette!=null&&palette.length>=3 ? new int[]{palette[0],palette[1],palette[2]} : wallpaper(context);
    }

    private static void custom(Activity activity, SharedPreferences prefs) {
        LinearLayout body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);
        int[] colors=colors(activity, prefs.getString(PALETTE, ""));
        EditText[] fields=new EditText[3];
        String[] labels={"背景色","文字色","アクセント色"};
        for(int i=0;i<3;i++){TextView label=new TextView(activity);label.setText(labels[i]);body.addView(label);fields[i]=new EditText(activity);fields[i].setSingleLine();fields[i].setText(hex(colors[i]));body.addView(fields[i]);}
        Button apply=new Button(activity);apply.setText("適用");body.addView(apply);
        HaiagaruDialog dialog=new HaiagaruDialog.Builder(activity).setTitle("配色を編集").setView(body).setNegativeButton("戻る",null).create();
        apply.setOnClickListener(v->{try{String value=fields[0].getText()+","+fields[1].getText()+","+fields[2].getText();parse(value);prefs.edit().putString(PALETTE,value).apply();dialog.dismiss();}catch(IllegalArgumentException error){Toast.makeText(activity,error.getMessage(),Toast.LENGTH_SHORT).show();}});
        dialog.show();
    }
}
