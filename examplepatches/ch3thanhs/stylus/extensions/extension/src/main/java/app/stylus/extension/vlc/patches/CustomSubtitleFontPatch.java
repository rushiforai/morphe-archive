package app.stylus.extension.vlc.patches;

import android.content.Context;
import android.system.Os;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class CustomSubtitleFontPatch {

    private static boolean configured;

    private CustomSubtitleFontPatch() {
    }

    /**
     * Injection point for LibVLC initialization.
     *
     * <p>Registers the bundled subtitle font with Fontconfig and selects it in FreeType.
     * Returns the original options if setup fails.
     */
    public static synchronized List<String> configure(Context context, List<String> options) {
        if (android.os.Build.VERSION.SDK_INT < 21) {
            return options;
        }

        if (!configured) {
            try {
                File dir = context.getDir("stylus_fonts", Context.MODE_PRIVATE);
                File font = new File(dir, "subtitle.ttf");
                File temp = File.createTempFile("subtitle", ".tmp", context.getCacheDir());
                try {
                    try (InputStream in = context.getAssets().open("stylus/subtitle.ttf");
                         FileOutputStream out = new FileOutputStream(temp)) {
                        byte[] buffer = new byte[16384];
                        int count;
                        while ((count = in.read(buffer)) != -1) {
                            out.write(buffer, 0, count);
                        }
                    }
                    Os.rename(temp.getPath(), font.getPath());
                } finally {
                    temp.delete();
                }

                // Give only this file a stable family name, retaining system glyph fallbacks.
                String xml = "<fontconfig><dir>" + dir + "</dir><dir>/system/fonts</dir>"
                        + "<cachedir>" + context.getCacheDir() + "/fontconfig</cachedir>"
                        + "<match target=\"scan\"><test name=\"file\"><string>" + font + "</string></test>"
                        + "<edit name=\"family\" mode=\"assign_replace\"><string>StylusSubtitle</string></edit>"
                        + "</match></fontconfig>";
                File config = new File(context.getFilesDir(), "stylus-fonts.conf");
                try (FileOutputStream out = new FileOutputStream(config)) {
                    out.write(xml.getBytes(StandardCharsets.UTF_8));
                }
                Os.setenv("FONTCONFIG_FILE", config.getPath(), true);
                configured = true;
            } catch (Exception e) {
                Log.w("Stylus", "Using VLC's default subtitle font", e);
                return options;
            }
        }
        List<String> result = options == null ? new ArrayList<>() : new ArrayList<>(options);
        result.add("--freetype-font=StylusSubtitle");
        return result;
    }
}
