/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.goodreads;

import android.app.Activity;
import android.app.Dialog;
import android.app.Fragment;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.function.IntConsumer;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;
import app.fakh.extension.shared.RestartBar;

/**
 * Replaces the fonts the app bundles for its text (Proxima Nova and Copernicus) with the system font or a font file the
 * user picks. Every
 * font resource is loaded by one ResourcesCompat.loadFont, which asks {@link #override} first. The icon and
 * handwriting fonts the app loads from its assets are left alone.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class CustomFont {
    /** The id the row is registered under. */
    public static final String ID = "fakh_custom_font";

    private static final String NAME_KEY = "fakh_custom_font_name";
    private static final String SYSTEM_KEY = "fakh_custom_font_system";
    private static final String FILE = "fakh_custom_font";
    private static final SparseArray<Typeface> CACHE = new SparseArray<>();
    private static Typeface base;
    private static boolean loaded;
    private static WeakReference<TextView> title = new WeakReference<>(null);

    private CustomFont() {
    }

    /**
     * Injected at the start of the app's ResourcesCompat.loadFont. Returns the picked font in the weight and slant of
     * the font resource, or null to let the app load the resource itself.
     *
     * @param context the context the font is loaded for
     * @param value   the resolved font resource, whose string is its file path
     * @param style   the text style the resource is loaded for
     * @return the typeface that takes the place of the font, or null
     */
    public static synchronized Typeface override(Context context, TypedValue value, int style) {
        try {
            if (value == null || value.string == null) return null;
            String path = value.string.toString();
            String name = path.substring(path.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
            if (!name.startsWith("proximanova") && !name.contains("copernicus")) return null;
            if (!loaded) {
                loaded = true;
                File file = new File(context.getFilesDir(), FILE);
                base = !system() && file.exists() ? new Typeface.Builder(file).build() : null;
            }
            Typeface face = system() ? Typeface.DEFAULT : base;
            if (face == null) return null;
            // A family file lists its fonts, so the text style says which one is wanted.
            boolean family = name.endsWith(".xml");
            boolean italic = family ? (style & Typeface.ITALIC) != 0 : name.contains("italic");
            int weight = family ? ((style & Typeface.BOLD) != 0 ? 700 : 400) : weight(name);
            int key = weight * 2 + (italic ? 1 : 0);
            Typeface typeface = CACHE.get(key);
            if (typeface == null) {
                typeface = Typeface.create(face, weight, italic);
                CACHE.put(key, typeface);
            }
            return typeface;
        } catch (RuntimeException failure) {
            return null;
        }
    }

    /** The label of the font file choice: its file name while it is chosen, like the summary under the row. */
    private static String fileLabel() {
        String name = Features.text(NAME_KEY, "");
        return system() || name.isEmpty() ? I18n.tr("Font file") : name;
    }

    private static boolean system() {
        return !Features.text(SYSTEM_KEY, "").isEmpty();
    }

    private static int weight(String name) {
        if (name.contains("heavy") || name.contains("extrabold")) return 800;
        if (name.contains("semibold")) return 600;
        if (name.contains("bold")) return 700;
        if (name.contains("medium")) return 500;
        if (name.contains("light")) return 300;
        return 400;
    }

    /**
     * Wires the Custom font row of the Settings screen: its title with the picked file under it, and what a tap does.
     * A row of a patch that is not in the app stays hidden.
     *
     * @param root the view of the Settings screen
     */
    public static void row(View root) {
        try {
            View row = root.findViewWithTag(ID);
            if (row == null || !Features.has(ID)) return;
            row.setVisibility(View.VISIBLE);
            ((TextView) ((ViewGroup) row).getChildAt(0)).setText(I18n.tr("Font style"));
            TextView value = (TextView) ((ViewGroup) row).getChildAt(1);
            title = new WeakReference<>(value);
            show(value);
            row.setOnClickListener(view -> {
                Activity activity = activity(view.getContext());
                if (activity == null) return;
                choose(activity, new String[]{I18n.tr("Default"), I18n.tr("System font"), fileLabel()},
                        system() ? 1 : Features.text(NAME_KEY, "").isEmpty() ? 0 : 2, which -> {
                    if (which == 2) {
                        pick(activity);
                        return;
                    }
                    new File(activity.getFilesDir(), FILE).delete();
                    Features.setText(NAME_KEY, "");
                    Features.setText(SYSTEM_KEY, which == 1 ? "1" : "");
                    show(title.get());
                    RestartBar.show(activity, 0, false);
                });
            });
        } catch (RuntimeException ignored) {
            // The screen keeps its own rows.
        }
    }

    /**
     * Shows the choices the way the app shows its own, such as the Theme choices: its picker layout, with the chosen row
     * checked. With Material 3 Expressive on they sit in a rounded card in the app's colors and text styles instead.
     */
    private static void choose(Activity activity, String[] items, int selected, IntConsumer picked) {
        if (!Features.on(Theme.EXPRESSIVE)) {
            chooseAsApp(activity, items, selected, picked);
            return;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        int horizontal = Math.round(24 * density);
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(activity.getColor(resource(activity, "colorBackgroundAlt", "color")));
        surface.setCornerRadius((Features.on(Theme.EXPRESSIVE) ? 28 : 12) * density);
        column.setBackground(surface);
        column.setPadding(0, Math.round(8 * density), 0, Math.round(8 * density));
        TextView heading = new TextView(activity, null, 0, resource(activity, "subheader_folio", "style"));
        heading.setText(I18n.tr("Font style"));
        heading.setPadding(horizontal, Math.round(16 * density), horizontal, Math.round(8 * density));
        column.addView(heading);
        TypedValue ripple = new TypedValue();
        activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
        for (int i = 0; i < items.length; i++) {
            int index = i;
            TextView item = new TextView(activity, null, 0, resource(activity, "body2", "style"));
            item.setText(items[i]);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setMinHeight(Math.round(56 * density));
            item.setPadding(horizontal, 0, horizontal, 0);
            item.setBackgroundResource(ripple.resourceId);
            item.setOnClickListener(view -> {
                dialog.dismiss();
                picked.accept(index);
            });
            column.addView(item, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        dialog.setContentView(column);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        dialog.show();
        int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - Math.round(48 * density), Math.round(360 * density));
        dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** The choices in the picker layout of the app, as its Theme and Language pickers show theirs. */
    private static void chooseAsApp(Activity activity, String[] items, int selected, IntConsumer picked) {
        Dialog dialog = new Dialog(activity);
        LayoutInflater inflater = LayoutInflater.from(activity);
        View root = inflater.inflate(resource(activity, "picker", "layout"), null, false);
        ((TextView) root.findViewById(resource(activity, "picker_header", "id"))).setText(I18n.tr("Font style"));
        View list = root.findViewById(resource(activity, "option_list", "id"));
        ViewGroup parent = (ViewGroup) list.getParent();
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        ViewGroup.LayoutParams params = list.getLayoutParams();
        parent.removeView(list);
        parent.addView(rows, params);
        for (int i = 0; i < items.length; i++) {
            int index = i;
            View row = inflater.inflate(resource(activity, "picker_option_item", "layout"), rows, false);
            ((TextView) row.findViewById(resource(activity, "option", "id"))).setText(items[i]);
            row.findViewById(resource(activity, "chosen_option", "id")).setVisibility(i == selected ? View.VISIBLE : View.INVISIBLE);
            row.setOnClickListener(view -> {
                dialog.dismiss();
                picked.accept(index);
            });
            rows.addView(row);
        }
        dialog.setContentView(root);
        dialog.show();
    }

    private static int resource(Context context, String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    /** Writes the picked file under the title. */
    private static void show(TextView value) {
        if (value == null) return;
        String name = Features.text(NAME_KEY, "");
        value.setText(system() ? I18n.tr("System font") : name.isEmpty() ? I18n.tr("Default") : name);
    }

    private static void pick(Activity activity) {
        activity.getFragmentManager().beginTransaction().add(new Picker(), "fakh_font").commitAllowingStateLoss();
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /**
     * Starts the system file picker and keeps the font it returns, then removes itself. Public with a public
     * constructor, so the system can restore it if the app is recreated while the picker is open.
     */
    public static final class Picker extends Fragment {
        private static final int REQUEST = 7104;

        @Override
        public void onCreate(Bundle state) {
            super.onCreate(state);
            if (state != null) return;
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")
                    .addCategory(Intent.CATEGORY_OPENABLE), REQUEST);
        }

        @Override
        public void onActivityResult(int request, int result, Intent data) {
            Activity activity = getActivity();
            getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            Uri uri = data == null ? null : data.getData();
            if (request != REQUEST || result != Activity.RESULT_OK || uri == null || activity == null) return;
            File target = new File(activity.getFilesDir(), FILE);
            File temp = new File(activity.getFilesDir(), FILE + ".tmp");
            try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                Files.copy(in, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (new Typeface.Builder(temp).build() == null) throw new IllegalArgumentException("Not a font");
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception failure) {
                temp.delete();
                Toast.makeText(activity, I18n.tr("This file is not a font"), Toast.LENGTH_SHORT).show();
                return;
            }
            Features.setText(NAME_KEY, name(activity, uri));
            Features.setText(SYSTEM_KEY, "");
            show(title.get());
            RestartBar.show(activity, 0, false);
        }

        /** The file name the picker shows for the font, or a fallback when the provider gives none. */
        private static String name(Context context, Uri uri) {
            try (Cursor cursor = context.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                if (cursor != null && cursor.moveToFirst() && cursor.getString(0) != null) return cursor.getString(0);
            } catch (RuntimeException ignored) {
                // The font is kept under a generic name.
            }
            return I18n.tr("Font file");
        }
    }
}
