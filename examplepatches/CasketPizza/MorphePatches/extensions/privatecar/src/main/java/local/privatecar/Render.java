package local.privatecar;

import android.content.Context;
import android.content.SharedPreferences;
import com.waze.copilot.data.ab;
import com.waze.jni.protos.copilot.data.CarRenderingInfo;
import com.waze.jni.protos.copilot.data.LightingRenderingInfo;
import java.io.File;
import java.io.IOException;

public final class Render {
    static final String MODEL = "obj", TEXTURE = "png";
    private static Context app;
    private static ab dispatcher;
    private static CarRenderingInfo original;

    public static synchronized void init(Context context) {
        app = context.getApplicationContext();
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("local.privatecar.v1", Context.MODE_PRIVATE);
    }

    static CarFiles files(Context context) {
        return new CarFiles(new File(context.getNoBackupFilesDir(), "local.privatecar"),
                new File(context.getFilesDir().getParentFile(), "waze/skins/default/cars"));
    }

    static boolean available(Context context, String type) {
        return files(context).available(prefs(context).getString(type, ""));
    }

    static String percent(SharedPreferences p) {
        return p.getString("sizePercent", Integer.toString(p.getInt("size", 100)));
    }

    public static synchronized CarRenderingInfo select(ab manager, CarRenderingInfo stock) {
        dispatcher = manager;
        original = stock;
        return current();
    }

    static synchronized void refresh() {
        // Use the same dispatcher as Waze; never write to its car choice or sync state.
        if (dispatcher != null && original != null) dispatcher.a(current());
    }

    private static CarRenderingInfo current() {
        try {
            if (app == null) return original;
            SharedPreferences p = prefs(app);
            String obj = p.getString(MODEL, "");
            String png = p.getString(TEXTURE, "");
            CarFiles assets = files(app);
            if (assets.available(obj)) assets.prepare(obj);
            if (assets.available(png)) assets.prepare(png);
            if (!p.getBoolean("enabled", false) ||
                    !assets.available(obj) || !assets.available(png)) return original;
            String texture = "cars/" + png.substring(0, png.length() - 4);
            float scale = CarSize.scale(percent(p));
            if (!Float.isFinite(scale)) scale = 2.5f;
            LightingRenderingInfo light = (LightingRenderingInfo) LightingRenderingInfo.newBuilder()
                    .setAmbientIntensity(0.85f).setDiffuseIntensity(0.35f).build();
            return (CarRenderingInfo) CarRenderingInfo.newBuilder()
                    .setCarName("pc_" + obj.substring(3, 15) + png.substring(3, 15) + "_" + Integer.toHexString(Float.floatToIntBits(scale)))
                    .setModelFileName("cars/" + obj)
                    .setNormalTextureFilePath(texture).setShareTextureFilePath(texture)
                    .setTaxiTextureFilePath(texture).setScale(scale)
                    .setLightingInfo(light).build();
        } catch (IOException | RuntimeException | LinkageError failure) {
            return original;
        }
    }
}
