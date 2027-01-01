package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import java.io.*;
import java.net.URL;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.net.ssl.HttpsURLConnection;
import org.tukaani.xz.XZInputStream;

/** Downloads only the fixed Haiagaru releases and loads only verified libraries for this process ABI. */
public final class OptionalRuntimeAssets {
    private static final String RELEASE="https://github.com/areteruhiro/Haiagaru-Morphe/releases/download/1.88.3/";
    private static final String[] ABIS={"arm64-v8a","armeabi-v7a","x86","x86_64"};
    private static final String[] VPN_HASH={
        "d7c0122ed7deddfa328243adc6593cbf13c39f726cd5cd56741e02a6a6b6b3c6","20d8b0e9953956ebdf1032ef59e0762109dd19337a0e5cf47c8caf9c5a4c664a",
        "fa8c612eedf3c3cf95b9ccb5eef829270924f935bb78757ee4295a274aab794f","5e78306d412444fd9dfd023d62e75a62e95ec5d4aa596fe8de7f51a48e87e0bd"};
    private static final String[] REALM_HASH={
        "7693a9d21679f3e230f9f634459ff8102e30bd7ec73a764d7360df216d3099e0","eac1baf6b53bc93a58113c9499540bad38182845893a3309ef69c66016f5959e",
        "28bb4f6174f32eeb9c7f8c5849b7483902d95aa42d9ec71326467b9d360309fb","177ecc1fe13a7da1225c9b3ced87da66e7e6099675419d15dc6f09272193c6c9"};
    private static final String[] ORT_HASH={
        "e40f09d07dc53726b8bfbf48a7907673b8f86718a057655a62790a39874a7302","57048b8d54896d16355ee367bfc129c5925468ae503b681b8d0cd49ceefa468e",
        "213d91ebb0cfd511c18c0057c69145de0abc6bdc9c63429bf04dcdeaf3fd861a","972c17c056eaae946a415d9efdd8018b729639974df075e495f0092441478fb7"};
    private static final String[] ORT_JNI_HASH={
        "2cc3f16ab527959a81b572adebcfb71a25ea4b8547c9b92d705b423e9c822d39","d977cebd40e780d1ece419c182e27610e74e04ad3f0244e9acef887f0ffb0247",
        "375c7e60e5f11ac35f38b24682baa8e82d63d104c9bb3868db388118901dc45f","b8d1b251b7d5606cf5caa7db9738353c08efc4090ac90ca2aaab449bc263a10b"};
    private static final String[] IMAGE_NG_HASH = {
        "430a5cc57c285e9f7a8dede904eb998ad50c634e592baf7f06f8a896b2dea557",
        "ba8c1f290d797820695231f86a8de16c74d1fa10595ea33d9397791f0f93d52b",
        "1a8bad7f404050f259b9224e572106beb1326bc1c66c9856b4ecc58f5358df74",
        "a7597671e6685259cd27959040959786c2c5e8f5dfd8303746554b3644315f5b"
    };
    static final String IMAGE_NG_LIBRARY = "tensorflowlite_jni";
    static final String IMAGE_NG = "haiagaru-image-ng.zip";
    static final long IMAGE_NG_BYTES = 7196692;
    static final String VPN="haiagaru-image-vpn-v2.zip", REALM="haiagaru-storm-realm-runtime.zip", ORT="haiagaru-image-moderation-runtime.zip";
    static final long VPN_BYTES=13202365, REALM_BYTES=9341307, ORT_BYTES=30025352, MODEL_BYTES=11341885;
    private OptionalRuntimeAssets(){}

    static boolean supported(Context context){
        String version=RuntimeVersion.get(context);
        return "0.8.10.191 dev".equals(version)||"0.8.10.226 dev".equals(version)||"0.8.10.242 dev".equals(version);
    }
    private static int abi() throws IOException {
        boolean wide = Build.VERSION.SDK_INT >= 23
                ? android.os.Process.is64Bit() : System.getProperty("os.arch", "").contains("64");
        for(String compatible:wide?Build.SUPPORTED_64_BIT_ABIS:Build.SUPPORTED_32_BIT_ABIS)
            for(int i=0;i<ABIS.length;i++)if(ABIS[i].equals(compatible))return i;
        throw new IOException("この端末のCPUに対応するライブラリがありません");
    }
    private static File local(Context app,String library,String hash){
        return new File(app.getFilesDir(),"optional-runtime/"+hash.substring(0,16)+"/lib"+library+".so");
    }
    private static String[] hashes(String library){
        switch(library){
            case "gojni":return VPN_HASH;
            case "realm-jni":return REALM_HASH;
            case "onnxruntime":return ORT_HASH;
            case "onnxruntime4j_jni":return ORT_JNI_HASH;
            case IMAGE_NG_LIBRARY:return IMAGE_NG_HASH;
            default:return null;
        }
    }
    static boolean marker(Context app,String path){
        try(InputStream input=app.getAssets().open(path)){return input.read()>=0;}
        catch(IOException missing){return false;}
    }

    static boolean present(Context app,String library){
        return (!IMAGE_NG_LIBRARY.equals(library) && packaged(app, library)) || downloaded(app, library);
    }

    static boolean downloaded(Context app, String library) {
        try{return local(app,library,hashes(library)[abi()]).isFile();}
        catch(IOException error){return false;}
    }
    private static boolean packaged(Context app,String library){
        return new File(app.getApplicationInfo().nativeLibraryDir,"lib"+library+".so").isFile();
    }
    public static void loadLibrary(String name){
        Context app=Haiagaru.applicationContextForExtension();
        if(app!=null&&hashes(name)!=null)try{
            if ((!IMAGE_NG_LIBRARY.equals(name) || ImageNgRuntimeSafety.canLoadReplacement())
                    && loadDownloaded(app,name)) return;
        }catch(Exception error){throw new UnsatisfiedLinkError(error.getMessage());}
        System.loadLibrary(name);
        if (IMAGE_NG_LIBRARY.equals(name)) ImageNgRuntimeSafety.originalRuntimeLoaded(app);
    }
    public static void loadRealm(Context context,String name,String version){
        if("realm-jni".equals(name))try{
            if(loadDownloaded(context,name))return;
        }catch(Exception error){throw new UnsatisfiedLinkError(error.getMessage());}
        com.getkeepsafe.relinker.ReLinker.loadLibrary(context,name,version);
    }
    private static synchronized boolean loadDownloaded(Context app,String name) throws Exception{
        File file=local(app,name,hashes(name)[abi()]);
        if(!file.isFile())return false;
        if("onnxruntime4j_jni".equals(name)&&!loadDownloaded(app,"onnxruntime"))return false;
        try(InputStream input=new FileInputStream(file)){
            if(!digest(input).equals(hashes(name)[abi()]))throw new IOException("追加ライブラリの検証に失敗しました");
        }
        System.load(file.getAbsolutePath());
        return true;
    }
    static synchronized void download(Context app,String archive) throws Exception {
        final String[] libraries;
        final long size;
        switch(archive){
            case VPN:libraries=new String[]{"gojni"};size=VPN_BYTES;break;
            case REALM:libraries=new String[]{"realm-jni"};size=REALM_BYTES;break;
            case ORT:libraries=new String[]{"onnxruntime","onnxruntime4j_jni"};size=ORT_BYTES;break;
            case IMAGE_NG:libraries=new String[]{IMAGE_NG_LIBRARY};size=IMAGE_NG_BYTES;break;
            default:throw new IOException("非対応の追加ライブラリです");
        }
        boolean ready = true;
        for (String library : libraries) ready &= present(app, library);
        if (ready) return;
        int abi=abi();
        File cache=File.createTempFile("haiagaru-runtime-",".zip",app.getCacheDir());
        try {
            try (OutputStream out = new FileOutputStream(cache)) {
                fetch(RELEASE + archive, out, size);
            }
            try(ZipFile zip=new ZipFile(cache)){
                for(String name:libraries){
                    String path=(archive.equals(ORT)?"lib/":archive.equals(IMAGE_NG)?"":"jni/")+ABIS[abi]+"/lib"+name+".so"+(archive.equals(REALM)?".xz":"");
                    ZipEntry entry=zip.getEntry(path);
                    if(entry==null||entry.isDirectory())throw new IOException("追加ライブラリが見つかりません");
                    String expected=hashes(name)[abi];
                    File target=local(app,name,expected);
                    File directory=target.getParentFile();
                    if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("保存先を作成できません");
                    File temporary=File.createTempFile("library-", ".tmp",directory);
                    try {
                        try(FileOutputStream output=new FileOutputStream(temporary);
                            InputStream compressed=zip.getInputStream(entry);
                            InputStream input=archive.equals(REALM)?new XZInputStream(compressed,98304):compressed){
                            if(!temporary.setReadOnly())throw new IOException("追加ライブラリを書き込み禁止にできません");
                            MessageDigest hash=MessageDigest.getInstance("SHA-256");
                            copy(new DigestInputStream(input,hash),output,64L*1024*1024);
                            if(!expected.equals(hex(hash.digest())))throw new IOException("追加ライブラリの検証に失敗しました");
                            output.getFD().sync();
                        }
                        android.system.Os.rename(temporary.getPath(),target.getPath());
                    }finally{temporary.delete();}
                }
            }
        }finally{cache.delete();}
    }
    static void fetch(String url, OutputStream output, long bytes) throws IOException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            if (connection.getResponseCode() != 200) throw new IOException("追加ファイルを取得できませんでした");
            try (InputStream input = connection.getInputStream()) {
                if (copy(input, output, bytes) != bytes) throw new IOException("追加ファイルの容量が一致しません");
            }
        } finally {
            connection.disconnect();
        }
    }

    private static long copy(InputStream input,OutputStream output,long limit) throws IOException{
        byte[] bytes=new byte[8192];long used=0;
        for(int count;(count=input.read(bytes))!=-1;){
            used+=count;if(used>limit)throw new IOException("追加ファイルの容量が上限を超えています");
            output.write(bytes,0,count);
        }
        return used;
    }
    private static String digest(InputStream input) throws Exception{
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        byte[] bytes=new byte[8192];
        for(int n;(n=input.read(bytes))!=-1;)digest.update(bytes,0,n);
        return hex(digest.digest());
    }
    static String hex(byte[] bytes){
        StringBuilder result=new StringBuilder(bytes.length*2);
        for(byte b:bytes)result.append(String.format(Locale.ROOT,"%02x",b&255));
        return result.toString();
    }
    private static final int SETTINGS_REFRESH_TAG = 0x7e0b019a;

    static void bindSettingsRefresh(LinearLayout root, Runnable refresh) {
        root.setTag(SETTINGS_REFRESH_TAG, refresh);
    }

    private static void refreshSettings(LinearLayout root) {
        for (android.view.View view = root; view != null;) {
            Object callback = view.getTag(SETTINGS_REFRESH_TAG);
            if (callback instanceof Runnable) {
                ((Runnable) callback).run();
                return;
            }
            android.view.ViewParent parent = view.getParent();
            view = parent instanceof android.view.View ? (android.view.View) parent : null;
        }
    }

    interface Install {void run() throws Exception;}
    private interface DownloadSize {long bytes();}
    private interface Installed {boolean isReady();}
    static void addDownload(Activity activity, LinearLayout root, long bytes, Install install, Runnable ready) {
        addDownload(activity, root, bytes, false, install, ready);
    }

    static void addDownload(Activity activity, LinearLayout root, long bytes, boolean installed,
                            Install install, Runnable ready) {
        addDownload(activity, root, "この機能を利用する（ダウンロード）", () -> bytes, installed, install, ready);
    }

    private static void addDownload(Activity activity, LinearLayout root, String label, DownloadSize bytes,
                                    boolean installed, Install install, Runnable ready) {
        Button button = new Button(activity);
        button.setText(label);
        button.setEnabled(!installed);
        root.addView(button);
        TextView size = new TextView(activity);
        Runnable showSize = () -> size.setText("ダウンロード容量 " + android.text.format.Formatter.formatFileSize(activity, bytes.bytes()));
        showSize.run();
        root.addView(size);
        TextView status = new TextView(activity);
        status.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setText(installed ? "ダウンロードが完了しました" : "");
        status.setVisibility(installed ? android.view.View.VISIBLE : android.view.View.GONE);
        root.addView(status);

        button.setOnClickListener(v -> {
            button.setEnabled(false);
            status.setText("ダウンロード中");
            status.setVisibility(android.view.View.VISIBLE);
            refreshSettings(root);
            new Thread(() -> {
                try {
                    install.run();
                    activity.runOnUiThread(() -> {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        status.setText("ダウンロードが完了しました");
                        ready.run();
                        refreshSettings(root);
                    });
                } catch (Exception error) {
                    activity.runOnUiThread(() -> {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        status.setText("ダウンロードに失敗しました。もう一度お試しください。");
                        showSize.run();
                        button.setEnabled(true);
                        refreshSettings(root);
                        if (error.getMessage() != null)
                            android.widget.Toast.makeText(activity, error.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                    });
                }
            }, "Haiagaru-optional-download").start();
        });
    }
    private static final class FeatureDownload {
        final String name;
        final DownloadSize bytes;
        final Installed installed;
        final Install install;
        final String[] settings;

        FeatureDownload(String name, DownloadSize bytes, Installed installed, Install install, String... settings) {
            this.name = name;
            this.bytes = bytes;
            this.installed = installed;
            this.install = install;
            this.settings = settings;
        }
    }

    static void addLibrarySettings(Activity activity, LinearLayout root) {
        if (!supported(activity)) return;
        Button libraries = new Button(activity);
        libraries.setText("追加ライブラリ");
        libraries.setOnClickListener(v -> showLibraries(activity, null));
        root.addView(libraries);
    }

    private static List<FeatureDownload> libraries(Context app) {
        List<FeatureDownload> downloads = new ArrayList<>();
        if (ImageVpnController.canDownload(app)) {
            downloads.add(new FeatureDownload("画像取得専用VPN", () -> VPN_BYTES,
                    () -> ImageVpnController.available() || present(app, "gojni"), () -> downloadVpn(app), "imageVpnEnabled"));
        }
        if (ImageModeration.canDownload(app)) {
            downloads.add(new FeatureDownload("成人向け・グロ画像の自動検出", () -> ImageModeration.downloadBytes(app),
                    () -> ImageModeration.available(app), () -> ImageModeration.download(app),
                    ImageModeration.ADULT, ImageModeration.GORE, ImageModeration.LIST));
        }
        if (!marker(app, "haiagaru/storm-realm-installed")) {
            downloads.add(new FeatureDownload("したらばStormバックアップ復元", () -> REALM_BYTES,
                    () -> present(app, "realm-jni"), () -> download(app, REALM)));
        }
        if (MaterialYouThemes.available(app) && !MaterialYouThemes.legacyOptIn(app)) {
            downloads.add(new FeatureDownload("Material You", () -> MaterialYouThemes.DOWNLOAD_BYTES,
                    () -> MaterialYouThemes.presetsDownloaded(app), () -> MaterialYouThemes.downloadPresets(app)));
        }
        if ("0.8.10.191 dev".equals(RuntimeVersion.get(app))
                && !ImageNgRuntimeSafety.bundledFix(app)) {
            downloads.add(new FeatureDownload("191の標準Image NG修正（取得後に再起動）", () -> IMAGE_NG_BYTES,
                    () -> downloaded(app, IMAGE_NG_LIBRARY), () -> ImageNgRuntimeSafety.downloadFix(app)));
        }
        if (!EmojiFontFallback.bundledFont(app)) {
            downloads.add(new FeatureDownload("絵文字フォント", () -> EmojiFontFallback.DOWNLOAD_BYTES,
                    () -> EmojiFontFallback.downloadedFont(app), () -> EmojiFontFallback.downloadFont(app)));
        }
        return downloads;
    }

    static void downloadVpn(Context app) throws Exception {
        download(app, VPN);
        ImageVpnController.initialize(app);
    }

    private static long remainingBytes(List<FeatureDownload> downloads) {
        long total = 0;
        for (FeatureDownload item : downloads) if (!item.installed.isReady()) total += item.bytes.bytes();
        return total;
    }

    private static void showLibraries(Activity activity, Boolean bulk) {
        Context app = activity.getApplicationContext();
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(content);
        HaiagaruDialog dialog = new HaiagaruDialog.Builder(activity)
                .setTitle(bulk == null ? "追加ライブラリ" : bulk ? "一括ダウンロード" : "個別ダウンロード")
                .setView(scroll).setNegativeButton("閉じる", null).create();
        if (bulk == null) {
            for (boolean all : new boolean[] {true, false}) {
                Button choice = new Button(activity);
                choice.setText(all ? "一括ダウンロード" : "個別ダウンロード");
                choice.setOnClickListener(v -> {
                    dialog.dismiss();
                    showLibraries(activity, all);
                });
                content.addView(choice);
            }
        } else {
            List<FeatureDownload> downloads = libraries(app);
            if (bulk) {
                long remaining = remainingBytes(downloads);
                TextView items = new TextView(activity);
                StringBuilder names = new StringBuilder();
                for (FeatureDownload item : downloads) {
                    if (item.installed.isReady()) continue;
                    if (names.length() > 0) names.append('\n');
                    names.append(item.name);
                }
                items.setText(remaining == 0 ? "取得できる追加ライブラリはすべて導入済みです" : names.toString());
                content.addView(items);
                if (remaining > 0) addDownload(activity, content, "一括ダウンロード",
                        () -> remainingBytes(downloads), false, () -> {
                            for (FeatureDownload item : downloads) {
                                if (item.installed.isReady()) continue;
                                try { item.install.run(); }
                                catch (Exception failure) {
                                    throw new IOException(item.name + "のダウンロードに失敗しました", failure);
                                }
                            }
                        }, () -> {});
            } else {
                if (downloads.isEmpty()) {
                    TextView message = new TextView(activity);
                    message.setText("取得できる追加ライブラリはすべて導入済みです");
                    content.addView(message);
                }
                for (FeatureDownload item : downloads) {
                    TextView name = new TextView(activity);
                    name.setText(item.name);
                    content.addView(name);
                    List<android.widget.Switch> toggles = new ArrayList<>();
                    addDownload(activity, content, "この機能を利用する（ダウンロード）", item.bytes,
                            item.installed.isReady(), item.install, () -> {
                                for (android.widget.Switch toggle : toggles) toggle.setEnabled(true);
                            });
                    LiveSettings live = new LiveSettings(FeatureSwitches.prefs(app), () -> {});
                    for (String key : item.settings) {
                        String label;
                        switch (key) {
                            case "imageVpnEnabled": label = "VPN Gateで対象の画像を取得（実験的）"; break;
                            case ImageModeration.ADULT: label = "成人向け画像を検出してモザイク"; break;
                            case ImageModeration.GORE: label = "グロ画像を検出してモザイク"; break;
                            case ImageModeration.LIST: label = "スレ一覧の画像にも自動検出を適用する"; break;
                            default: continue;
                        }
                        android.widget.Switch toggle = Haiagaru.addSwitch(content, activity, label,
                                FeatureSwitches.prefs(app).getBoolean(key, false));
                        toggle.setEnabled(item.installed.isReady());
                        live.toggle(toggle, key, "imageVpnEnabled".equals(key)
                                ? () -> ImageVpnController.setEnabled(toggle.isChecked()) : null);
                        toggles.add(toggle);
                    }
                }
            }
        }
        dialog.show();
    }

}
