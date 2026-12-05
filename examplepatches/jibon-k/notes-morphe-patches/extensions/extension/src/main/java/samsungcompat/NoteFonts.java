package samsungcompat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;
import android.util.Xml;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Fonts for note text. The S Pen text engine draws a text span in the font its {@code SpenFontNameSpan} names,
 * looked up by font file name without extension (e.g. "NotoSerif-Regular"); an unknown name falls back to the
 * default font. System fonts come from fonts.xml. Imported fonts live in the app's private files/fonts and are
 * registered with the engine of this process only (native {@code FontManager::AddFont}) on every start.
 */
public final class NoteFonts {
    private static final String TAG = "NotesFonts";
    private static final String SPAN = "com.samsung.android.sdk.pen.document.textspan.SpenFontNameSpan";
    private static final String SPAN_BASE = "com.samsung.android.sdk.pen.document.textspan.SpenTextSpanBase";
    private static final String SHAPE = "com.samsung.android.sdk.pen.document.SpenObjectShape";
    private static final String BUTTON_TAG = "notes_font_button";

    private static Context app;
    private static Boolean nativeReady;
    private static final Set<String> registered = new HashSet<>();

    private NoteFonts() {}

    private static native boolean nativeAddFont(String path);

    // ---- Engine start: register imported fonts ----

    /** Called at the start of SpenFontManager.setSystemFontPath(Context), once the text engine is loaded. Never throws. */
    public static void onFontEngine(Context context) {
        try {
            if (context == null) return;
            if (app == null) app = context.getApplicationContext();
            File[] files = dir(app).listFiles();
            if (files == null) return;
            for (File f : files) register(f);
        } catch (Throwable t) {
            Log.e(TAG, "Registering imported fonts failed", t);
        }
    }

    private static synchronized boolean register(File font) {
        if (registered.contains(font.getPath())) return true;
        if (nativeReady == null) {
            try {
                System.loadLibrary("notesfonts");
                nativeReady = true;
            } catch (Throwable t) {
                Log.e(TAG, "libnotesfonts not loaded", t);
                nativeReady = false;
            }
        }
        if (!nativeReady || !nativeAddFont(font.getPath())) return false;
        registered.add(font.getPath());
        return true;
    }

    private static File dir(Context context) {
        return new File(context.getFilesDir(), "fonts");
    }

    // ---- Toolbar button ----

    /** Called at the start of RtToolbarMenuItemManager.initTableAndFormatButtons(): adds "Font" after the size button. */
    public static void onToolbar(Object itemManager) {
        try {
            View menu = (View) field(itemManager, "rtMenuView");
            Object presenter = field(itemManager, "presenter");
            if (menu == null || presenter == null) return;
            Context context = menu.getContext();
            int id = context.getResources().getIdentifier("richtext_font_size", "id",
                    ResourcePackage.get(context.getPackageName()));
            View size = id == 0 ? null : menu.findViewById(id);
            if (size == null || !(size.getParent() instanceof ViewGroup)) return;
            ViewGroup row = (ViewGroup) size.getParent();
            if (row.findViewWithTag(BUTTON_TAG) != null) return;

            TextView button = new TextView(context);
            button.setTag(BUTTON_TAG);
            button.setText("Font");
            button.setContentDescription("Font");
            button.setGravity(android.view.Gravity.CENTER);
            button.setSingleLine(true);
            button.setFocusable(false);
            TextView sample = findText(size);
            if (sample != null) {
                button.setTextColor(sample.getTextColors());
                button.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, sample.getTextSize());
            }
            if (size.getBackground() != null && size.getBackground().getConstantState() != null) {
                button.setBackground(size.getBackground().getConstantState().newDrawable().mutate());
            }
            int pad = (int) (8 * context.getResources().getDisplayMetrics().density);
            button.setPadding(pad, 0, pad, 0);
            ViewGroup.LayoutParams lp = size.getLayoutParams();
            ViewGroup.LayoutParams own;
            if (row instanceof android.widget.LinearLayout && lp instanceof ViewGroup.MarginLayoutParams) {
                android.widget.LinearLayout.LayoutParams l = new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, lp.height);
                ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
                l.setMargins(m.leftMargin, m.topMargin, m.rightMargin, m.bottomMargin);
                l.gravity = android.view.Gravity.CENTER_VERTICAL;
                own = l;
            } else {
                own = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, lp.height);
            }
            row.addView(button, row.indexOfChild(size) + 1, own);
            button.setOnClickListener(v -> showPicker(v.getContext(), field(presenter, "mTextManager")));
        } catch (Throwable t) {
            Log.e(TAG, "Adding the Font button failed", t);
        }
    }

    private static TextView findText(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView t = findText(group.getChildAt(i));
                if (t != null) return t;
            }
        }
        return null;
    }

    // ---- Picker ----

    private static final class Choice {
        final String label;
        final String name; // span font name; "" = default font, null = import action
        final File file;   // preview typeface; imported fonts can be removed

        Choice(String label, String name, File file) {
            this.label = label;
            this.name = name;
            this.file = file;
        }
    }

    private static void showPicker(Context context, Object textManager) {
        List<Choice> choices = new ArrayList<>();
        choices.add(new Choice("Default", "", null));
        for (Map.Entry<String, String> e : systemFonts().entrySet()) {
            choices.add(new Choice(e.getKey(), e.getValue(), new File("/system/fonts/" + e.getValue() + ext(e.getValue()))));
        }
        File[] imported = dir(context).listFiles();
        if (imported != null) {
            java.util.Arrays.sort(imported);
            for (File f : imported) choices.add(new Choice(baseName(f.getName()), baseName(f.getName()), f));
        }
        choices.add(new Choice("Import font…", null, null));

        ArrayAdapter<Choice> adapter = new ArrayAdapter<Choice>(context, android.R.layout.simple_list_item_1, choices) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                Choice c = getItem(position);
                view.setText(c.label);
                view.setTypeface(preview(c.file));
                return view;
            }
        };
        AlertDialog dialog = new AlertDialog.Builder(context)
            .setTitle("Font")
            .setAdapter(adapter, (d, which) -> {
                Choice c = choices.get(which);
                if (c.name == null) {
                    startImport(context);
                } else {
                    apply(context, textManager, c.name);
                }
            })
            .setNegativeButton("Cancel", null)
            .create();
        dialog.getListView().setOnItemLongClickListener((parent, view, position, id) -> {
            Choice c = choices.get(position);
            if (c.file == null || !c.file.getPath().startsWith(dir(context).getPath())) return false;
            new AlertDialog.Builder(context)
                .setMessage("Remove " + c.label + "? Text in this font shows in the default font.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove", (d, w) -> {
                    c.file.delete();
                    dialog.dismiss();
                })
                .show();
            return true;
        });
        dialog.show();
    }

    private static final Map<String, Typeface> previews = new java.util.HashMap<>();

    private static Typeface preview(File file) {
        if (file == null) return Typeface.DEFAULT;
        Typeface t = previews.get(file.getPath());
        if (t == null) {
            try {
                t = Typeface.createFromFile(file);
            } catch (Throwable e) {
                t = Typeface.DEFAULT;
            }
            previews.put(file.getPath(), t);
        }
        return t;
    }

    /** Puts the font on the selection (or on what is typed next at the cursor), like the size menu does. */
    private static void apply(Context context, Object textManager, String name) {
        try {
            Object box = textManager == null ? null : field(textManager, "mCurFocusTextBox");
            if (box == null) {
                Toast.makeText(context, "Tap in the text first", Toast.LENGTH_SHORT).show();
                return;
            }
            Class<?> shape = Class.forName(SHAPE);
            int[] cursor = (int[]) textManager.getClass().getMethod("getCursor", shape).invoke(textManager, box);
            Object span = Class.forName(SPAN).getConstructor(int.class, int.class, int.class, String.class)
                    .newInstance(cursor[0], cursor[1], 3, name);
            shape.getMethod("appendTextSpan", Class.forName(SPAN_BASE)).invoke(box, span);
        } catch (Throwable t) {
            Log.e(TAG, "Applying font " + name + " failed", t);
        }
    }

    /** fonts.xml families that have a name, each with its regular font: label -> file name without extension. */
    private static Map<String, String> systemFonts() {
        Map<String, String> fonts = new LinkedHashMap<>();
        try (InputStream in = new FileInputStream("/system/etc/fonts.xml")) {
            XmlPullParser p = Xml.newPullParser();
            p.setInput(in, null);
            String family = null;
            for (int e = p.getEventType(); e != XmlPullParser.END_DOCUMENT; e = p.next()) {
                if (e == XmlPullParser.START_TAG && "family".equals(p.getName())) {
                    family = p.getAttributeValue(null, "name");
                } else if (e == XmlPullParser.START_TAG && "font".equals(p.getName()) && family != null) {
                    String weight = p.getAttributeValue(null, "weight");
                    String style = p.getAttributeValue(null, "style");
                    if ((weight == null || "400".equals(weight)) && (style == null || "normal".equals(style))) {
                        String file = fontFile(p);
                        String label = label(family);
                        if (new File("/system/fonts/" + file).isFile() && !fonts.containsValue(baseName(file))) {
                            fonts.put(label, baseName(file));
                        }
                        family = null;
                    }
                } else if (e == XmlPullParser.END_TAG && "family".equals(p.getName())) {
                    family = null;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Reading fonts.xml failed", t);
        }
        return fonts;
    }

    /** Text of the current &lt;font&gt; up to its end tag; variable fonts also hold &lt;axis&gt; children. */
    private static String fontFile(XmlPullParser p) throws Exception {
        StringBuilder text = new StringBuilder();
        for (int depth = 1; depth > 0; ) {
            int e = p.next();
            if (e == XmlPullParser.START_TAG) depth++;
            else if (e == XmlPullParser.END_TAG) depth--;
            else if (e == XmlPullParser.TEXT && depth == 1) text.append(p.getText());
        }
        return text.toString().trim();
    }

    private static String label(String family) {
        String s = family.replace('-', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String ext(String base) {
        return new File("/system/fonts/" + base + ".otf").isFile() ? ".otf" : ".ttf";
    }

    private static String baseName(String file) {
        int dot = file.lastIndexOf('.');
        return dot > 0 ? file.substring(0, dot) : file;
    }

    // ---- Import ----

    private static void startImport(Context context) {
        try {
            Intent intent = new Intent(context, FontPickerActivity.class);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Unable to open the font picker", e);
        }
    }

    static Intent createPickerIntent() {
        return new Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*")
            .putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
                "font/ttf", "font/otf", "font/sfnt", "application/x-font-ttf", "application/x-font-otf",
                "application/vnd.ms-opentype", "application/font-sfnt", "application/octet-stream" });
    }

    /** Copies the picked .ttf/.otf into files/fonts and registers it; the user then picks it from Font. */
    static void onFontPicked(Context context, Uri uri) {
        String message;
        File tmp = null;
        try {
            String name = displayName(context, uri);
            String lower = name == null ? "" : name.toLowerCase(java.util.Locale.ROOT);
            if (!lower.endsWith(".ttf") && !lower.endsWith(".otf")) {
                message = "Pick a .ttf or .otf font file";
            } else {
                String base = baseName(name).replaceAll("[^A-Za-z0-9_-]", "_");
                File dir = dir(context);
                dir.mkdirs();
                tmp = new File(dir, ".import");
                try (InputStream in = context.getContentResolver().openInputStream(uri);
                     OutputStream out = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[64 * 1024];
                    for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                }
                new android.graphics.fonts.Font.Builder(tmp).build(); // throws if it isn't a font
                File font = new File(dir, base + lower.substring(lower.length() - 4));
                if (!tmp.renameTo(font)) throw new java.io.IOException("rename failed");
                tmp = null;
                previews.remove(font.getPath());
                // The engine caches a failed name lookup, so text that already used this font needs a restart.
                message = register(font) ? base + " added. Choose it under Font. If a note already used it, reopen Notes."
                        : base + " was saved but can't be used on this device";
            }
        } catch (Throwable t) {
            Log.e(TAG, "Font import failed", t);
            message = "That file isn't a font Notes can use";
        } finally {
            if (tmp != null) tmp.delete();
        }
        Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_LONG).show();
    }

    private static String displayName(Context context, Uri uri) {
        try (Cursor c = context.getContentResolver().query(uri, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (Exception ignored) {
        }
        return uri.getLastPathSegment();
    }

    private static Object field(Object owner, String name) {
        for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }
}
