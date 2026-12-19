package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;
import app.larptok.extension.custom.AvatarDecor;
import app.larptok.extension.custom.Particles;
import app.larptok.extension.custom.ProfileFx;

/** Profile animations: the avatar decoration (with a live preview) and the profile effect. */
final class ProfileFxPage extends HubPage {
    static final String TITLE = "Profil-Animation";
    private static final int REQUEST_FILE = 0x4c50;

    private Preview preview;

    ProfileFxPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(ui.paragraph("Auf deinem eigenen Profil, nur auf diesem Gerät. Alle Animationen sind "
                + "selbst gezeichnet; mit „Eigene Datei“ kannst du ein animiertes GIF oder WebP nutzen, z. B. "
                + "eine freie Animation von LottieFiles als GIF heruntergeladen."));
        preview = new Preview(activity);
        list.addView(preview, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(200)));

        list.addView(ui.sectionHeader("Avatar-Dekoration"));
        int decor = Math.max(0, Arrays.asList(AvatarDecor.STYLES).indexOf(ProfileFx.decor()));
        list.addView(ui.choices(AvatarDecor.LABELS, decor, new Ui.Choice() {
            @Override
            public void chosen(int index) {
                String style = AvatarDecor.STYLES[index];
                if ("file".equals(style) && LarptokSettings.getString(ProfileFx.KEY_FILE, null) == null) {
                    pickFile();
                }
                LarptokSettings.setString(ProfileFx.KEY_DECOR, style);
                ProfileFx.changed();
                preview.reload();
            }
        }));

        list.addView(ui.sectionHeader("Profil-Effekt"));
        int effect = Math.max(0, Arrays.asList(ProfileFx.EFFECTS).indexOf(ProfileFx.effect()));
        list.addView(ui.choices(ProfileFx.EFFECT_LABELS, effect, new Ui.Choice() {
            @Override
            public void chosen(int index) {
                LarptokSettings.setString(ProfileFx.KEY_EFFECT, ProfileFx.EFFECTS[index]);
                ProfileFx.changed();
                preview.reload();
            }
        }));

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    @Override
    View actions() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(12));
        bar.addView(ui.button("Eigene Datei wählen (GIF/WebP)", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickFile();
            }
        }), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }

    private void pickFile() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*").putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/gif", "image/webp", "image/png"});
        try {
            activity.startActivityForResult(pick, REQUEST_FILE);
        } catch (Throwable t) {
            toast("Dateiauswahl nicht verfügbar");
        }
    }

    @Override
    void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_FILE || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = displayName(uri);
        if (name == null) name = "decoration";
        name = System.currentTimeMillis() + "_" + name.replaceAll("[^A-Za-z0-9._-]", "_");
        File target = new File(ProfileFx.dir(), name);
        try {
            InputStream in = activity.getContentResolver().openInputStream(uri);
            OutputStream out = new FileOutputStream(target);
            try {
                byte[] buffer = new byte[16384];
                int n;
                long total = 0;
                while ((n = in.read(buffer)) > 0) {
                    total += n;
                    if (total > 20L * 1024 * 1024) throw new IllegalStateException("decoration larger than 20 MB");
                    out.write(buffer, 0, n);
                }
            } finally {
                out.close();
                in.close();
            }
            if (ProfileFx.load(target) == null) {
                target.delete();
                toast("Diese Datei lässt sich nicht abspielen");
                return;
            }
            // Only the newest imported decoration is kept.
            File[] old = ProfileFx.dir().listFiles();
            if (old != null) for (File file : old) if (!file.equals(target)) file.delete();
            LarptokSettings.setString(ProfileFx.KEY_FILE, name);
            LarptokSettings.setString(ProfileFx.KEY_DECOR, "file");
            ProfileFx.changed();
            preview.reload();
            toast("Dekoration übernommen");
            activity.recreate();
        } catch (Throwable t) {
            target.delete();
            LarptokLog.e("Could not import the decoration", t);
            toast("Import fehlgeschlagen");
        }
    }

    private String displayName(Uri uri) {
        Cursor cursor = null;
        try {
            cursor = activity.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) return cursor.getString(0);
        } catch (Throwable ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    private void toast(String message) {
        Toast.makeText(activity, Tr.t(message), Toast.LENGTH_SHORT).show();
    }

    /** A stand-in avatar with the chosen decoration and effect, animated. */
    private final class Preview extends View {
        private final AvatarDecor decor = new AvatarDecor();
        private final Particles particles;
        private final Paint face = new Paint(Paint.ANTI_ALIAS_FLAG);
        private String style;
        private Drawable file;

        Preview(Context context) {
            super(context);
            particles = new Particles(context.getResources().getDisplayMetrics().density);
            face.setColor(ui.dark ? 0xFF3A3A3C : 0xFFD9D9DE);
            reload();
        }

        void reload() {
            style = ProfileFx.decor();
            file = "file".equals(style) ? ProfileFx.file() : null;
            if (file != null) file.setCallback(this);
            particles.reload(ProfileFx.effect(), 2, 100, getWidth(), getHeight());
            invalidate();
        }

        @Override
        protected boolean verifyDrawable(Drawable who) {
            return who == file || super.verifyDrawable(who);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = getHeight() * 0.28f;
            particles.draw(canvas, getWidth(), getHeight());
            canvas.drawCircle(cx, cy, r, face);
            decor.draw(canvas, style, cx, cy, r, System.nanoTime() / 1e9f, file);
            postInvalidateOnAnimation();
        }
    }
}
