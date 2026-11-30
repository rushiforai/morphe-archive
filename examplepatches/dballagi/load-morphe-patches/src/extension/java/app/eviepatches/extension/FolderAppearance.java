package app.eviepatches.extension;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public final class FolderAppearance {
    private static final String COLOUR = EviePreferences.FOLDER_COLOUR;

    private FolderAppearance() {}

    public static void background(ImageView image, int resource) {
        image.setImageResource(resource);
        if (EvieAppearance.preferences(image.getContext()).contains(COLOUR)) {
            tint(image, EvieAppearance.preferences(image.getContext()).getInt(COLOUR, 0));
        }
    }

    private static void tint(ImageView image, int colour) {
        BitmapDrawable original = (BitmapDrawable) image.getDrawable();
        Bitmap source = original.getBitmap();
        int[] pixels = new int[source.getWidth() * source.getHeight()];
        source.getPixels(pixels, 0, source.getWidth(), 0, 0, source.getWidth(), source.getHeight());
        Bitmap bitmap = Bitmap.createBitmap(source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        bitmap.setDensity(source.getDensity());
        bitmap.setPixels(FolderColours.tint(pixels, colour), 0, source.getWidth(), 0, 0,
                source.getWidth(), source.getHeight());
        BitmapDrawable drawable = new BitmapDrawable(image.getResources(), bitmap);
        drawable.setGravity(original.getGravity());
        image.setImageDrawable(drawable);
    }

    public static void settings(Object fragment, View root) {
        root.post(() -> {
            Context context = root.getContext();
            try {
                java.lang.reflect.Field folder = fragment.getClass().getDeclaredField("mFolder");
                folder.setAccessible(true);
                View open = (View) folder.get(fragment);
                ((ViewGroup) open.getParent()).removeView(open);
                ((View) EvieSettings.field(fragment, "mMockView").get(fragment)).setVisibility(View.INVISIBLE);
                LinearLayout target = root.findViewById(EvieAppearance.id(context, "mock_target"));
                target.setOrientation(LinearLayout.HORIZONTAL);
                target.setGravity(Gravity.CENTER);
                target.setPadding(dp(context, 16), dp(context, 12), dp(context, 16), dp(context, 12));
                target.getLayoutParams().height = dp(context, 240);
                target.setBackgroundColor(Color.TRANSPARENT);
                ImageView preview = FolderRendering.preview(context);
                preview.setTag("load_patches_folder_preview");
                FrameLayout frame = new FrameLayout(context);
                frame.addView(preview, new FrameLayout.LayoutParams(dp(context, 64), dp(context, 64), Gravity.CENTER));
                LinearLayout closedColumn = previewColumn(context, "Closed folder");
                closedColumn.addView(frame, 0, new LinearLayout.LayoutParams(-1, 0, 1));
                target.addView(closedColumn, new LinearLayout.LayoutParams(dp(context, 104), -1));
                LinearLayout openColumn = previewColumn(context, "Open folder");
                OpenPreview openFrame = new OpenPreview(context);
                openFrame.setContentDescription("Open folder preview");
                openFrame.addView(open);
                openColumn.addView(openFrame, 0, new LinearLayout.LayoutParams(-1, 0, 1));
                target.addView(openColumn, new LinearLayout.LayoutParams(0, -1, 1));
                refreshPreview(root);
                target.requestLayout();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Could not initialise the folder previews.", error);
            }
            View shape = root.findViewById(EvieAppearance.id(context, "folder_shape"));
            View innerSize = root.findViewById(EvieAppearance.id(context, "icon_size_seek"));
            TextView innerLabel = innerSize.findViewById(EvieAppearance.id(context, "label"));
            innerLabel.setText("App icons");
            innerLabel.setContentDescription("Size of icons inside an open folder");
            ViewGroup group = (ViewGroup) shape.getParent();
            int resource = context.getResources().getIdentifier("settings_activity_text_item", "layout", context.getPackageName());
            if (resource == 0) throw new IllegalStateException("Missing Evie settings row.");
            View row = LayoutInflater.from(context).inflate(resource, group, false);
            TextView title = row.findViewById(EvieAppearance.id(context, "line1"));
            TextView value = row.findViewById(EvieAppearance.id(context, "line2"));
            title.setText("Folder icon colour");
            Runnable refresh = () -> {
                value.setText(description(context));
                refreshPreview(root);
            };
            refresh.run();
            row.setOnClickListener(view -> choose(context, refresh));
            group.addView(row, group.indexOfChild(shape) + 1);
            View sizeRow = LayoutInflater.from(context).inflate(resource, group, false);
            ((TextView) sizeRow.findViewById(EvieAppearance.id(context, "line1"))).setText("Folder icon size");
            TextView sizeValue = sizeRow.findViewById(EvieAppearance.id(context, "line2"));
            Runnable sizeRefresh = () -> {
                sizeValue.setText(FolderRendering.percent(context) + "%");
                refreshPreview(root);
            };
            sizeRefresh.run();
            sizeRow.setOnClickListener(view -> chooseSize(context, sizeRefresh));
            group.addView(sizeRow, group.indexOfChild(row) + 1);
        });
    }

    private static LinearLayout previewColumn(Context context, String title) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        TextView caption = new TextView(context);
        caption.setText(title);
        caption.setGravity(Gravity.CENTER);
        EvieAppearance.text(caption, 14, true);
        caption.setTextColor(Color.WHITE);
        caption.setShadowLayer(dp(context, 2), 0, dp(context, 1), 0x99000000);
        column.addView(caption);
        return column;
    }

    private static final class OpenPreview extends ViewGroup {
        OpenPreview(Context context) {
            super(context);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            View folder = getChildAt(0);
            // Native Folder takes its width directly from the measure spec, even in wrap-content mode.
            folder.measure(MeasureSpec.makeMeasureSpec(getResources().getDisplayMetrics().widthPixels, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), MeasureSpec.getSize(heightSpec));
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            View folder = getChildAt(0);
            int width = folder.getMeasuredWidth();
            int height = folder.getMeasuredHeight();
            if (width == 0 || height == 0) return;
            float scale = Math.min(1f, Math.min(getWidth() / (float) width, getHeight() / (float) height));
            folder.layout(0, 0, width, height);
            folder.setPivotX(0);
            folder.setPivotY(0);
            folder.setScaleX(scale);
            folder.setScaleY(scale);
            folder.setTranslationX((getWidth() - width * scale) / 2f);
            folder.setTranslationY((getHeight() - height * scale) / 2f);
        }

        @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
            return false;
        }
    }

    private static void refreshPreview(View root) {
        ImageView preview = root.findViewWithTag("load_patches_folder_preview");
        if (preview == null) return;
        try {
            Class<?> storage = Class.forName("com.voxel.simplesearchlauncher.model.managers.SettingsStorage");
            background(preview, (Integer) storage.getMethod("getFolderShapeResourceId").invoke(
                    storage.getMethod("getInstance").invoke(null)));
            float scale = FolderRendering.percent(root.getContext()) / 100f;
            preview.setScaleX(scale);
            preview.setScaleY(scale);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not update the closed-folder preview.", error);
        }
    }

    public static void refresh(Object fragment) {
        try {
            View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
            if (root != null) refreshPreview(root);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not refresh the folder settings preview.", error);
        }
    }

    private static void chooseSize(Context context, Runnable refresh) {
        try {
            Class<?> storage = Class.forName("com.voxel.simplesearchlauncher.model.managers.SettingsStorage");
            int shape = (Integer) storage.getMethod("getFolderShapeResourceId").invoke(
                    storage.getMethod("getInstance").invoke(null));
            ImageView preview = FolderRendering.preview(context);
            background(preview, shape);
            SizeEditor.show(context, "Folder icon size", "Closed folder",
                    "Applies to all closed folders, including their miniature icons. "
                            + "App icon sizes, folder labels and touch targets stay unchanged.",
                    preview, FolderRendering.percent(context), size -> {
                        android.content.SharedPreferences.Editor editor = EvieAppearance.preferences(context).edit();
                        if (size == 100) editor.remove(FolderRendering.SIZE); else editor.putInt(FolderRendering.SIZE, size);
                        if (!EvieAppearance.save(context, editor)) return false;
                        refresh.run();
                        EvieAppearance.reload(context);
                        return true;
                    });
        } catch (ReflectiveOperationException error) {
            Log.e("EviePatches", "Could not open folder size settings.", error);
            Toast.makeText(context, "Could not open folder size settings.", Toast.LENGTH_LONG).show();
        }
    }

    private static String description(Context context) {
        if (!EvieAppearance.preferences(context).contains(COLOUR)) return "Default translucent white";
        int colour = EvieAppearance.preferences(context).getInt(COLOUR, 0);
        return String.format(Locale.ROOT, "#%06X, %d%% opacity", colour & 0x00ffffff,
                Math.round(Color.alpha(colour) * 100f / 255));
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static void choose(Context context, Runnable refresh) {
        final int shape;
        try {
            Class<?> storage = Class.forName("com.voxel.simplesearchlauncher.model.managers.SettingsStorage");
            shape = (Integer) storage.getMethod("getFolderShapeResourceId").invoke(
                    storage.getMethod("getInstance").invoke(null));
        } catch (ReflectiveOperationException error) {
            Log.e("EviePatches", "Could not open folder appearance settings.", error);
            Toast.makeText(context, "Could not open folder appearance settings.", Toast.LENGTH_LONG).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        Context dialogContext = builder.getContext();
        int padding = dp(context, 24);
        LinearLayout layout = new LinearLayout(dialogContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(padding, dp(context, 8), padding, 0);
        LinearLayout previewRow = new LinearLayout(dialogContext);
        previewRow.setGravity(Gravity.CENTER_VERTICAL);
        layout.addView(previewRow);
        final ImageView preview;
        try {
            preview = FolderRendering.preview(dialogContext);
        } catch (ReflectiveOperationException error) {
            Log.e("EviePatches", "Could not create folder preview.", error);
            Toast.makeText(context, "Could not create folder preview.", Toast.LENGTH_LONG).show();
            return;
        }
        preview.setImageResource(shape);
        int defaultColour = defaultColour((BitmapDrawable) preview.getDrawable());
        int initial = EvieAppearance.preferences(context).getInt(COLOUR, defaultColour);
        previewRow.addView(preview, new LinearLayout.LayoutParams(dp(context, 64), dp(context, 64)));
        LinearLayout caption = new LinearLayout(dialogContext);
        caption.setOrientation(LinearLayout.VERTICAL);
        caption.setPadding(dp(context, 16), 0, 0, 0);
        TextView previewTitle = new TextView(dialogContext);
        previewTitle.setText("Closed folder preview");
        EvieAppearance.text(previewTitle, 16, false);
        caption.addView(previewTitle);
        TextView previewDescription = new TextView(dialogContext);
        previewDescription.setText("Applies to all folders");
        EvieAppearance.text(previewDescription, 14, true);
        caption.addView(previewDescription);
        previewRow.addView(caption, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView label = new TextView(dialogContext);
        label.setText("Hex colour");
        EvieAppearance.text(label, 14, true);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMargins(0, dp(context, 20), 0, dp(context, 8));
        layout.addView(label, labelParams);
        FrameLayout field = new FrameLayout(dialogContext);
        layout.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 56)));
        EditText hex = new EditText(dialogContext);
        hex.setSingleLine(true);
        hex.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS |
                InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hex.setFilters(new InputFilter[] {new InputFilter.LengthFilter(6)});
        hex.setContentDescription("Folder colour RGB");
        hex.setTextSize(16);
        hex.setPadding(dp(context, 40), dp(context, 12), dp(context, 16), dp(context, 12));
        hex.setText(String.format(Locale.ROOT, "%06X", initial & 0x00ffffff));
        field.addView(hex, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView prefix = new TextView(dialogContext);
        prefix.setText("#");
        EvieAppearance.text(prefix, 16, true);
        prefix.setGravity(Gravity.CENTER_VERTICAL);
        prefix.setPadding(dp(context, 16), 0, 0, 0);
        prefix.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        field.addView(prefix, new FrameLayout.LayoutParams(dp(context, 36), ViewGroup.LayoutParams.MATCH_PARENT));
        HorizontalScrollView presets = new HorizontalScrollView(dialogContext);
        presets.setFillViewport(true);
        LinearLayout colours = new LinearLayout(dialogContext);
        colours.setGravity(Gravity.CENTER);
        String[] names = {"White", "Black", "Blue", "Green", "Purple", "Red"};
        String[] values = {"FFFFFF", "000000", "4285F4", "34A853", "A142F4", "EA4335"};
        Button[] swatches = new Button[names.length];
        for (int i = 0; i < names.length; i++) {
            Button button = new Button(dialogContext);
            int colour = 0xff000000 | Integer.parseInt(values[i], 16);
            int foreground = Color.luminance(colour) > 0.179 ? Color.BLACK : Color.WHITE;
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(colour);
            circle.setStroke(dp(context, 1), foreground & 0x00ffffff | 0x66000000);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            button.setBackgroundTintList(null);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(foreground & 0x00ffffff | 0x33000000),
                    new InsetDrawable(circle, dp(context, 4)), new InsetDrawable(mask, dp(context, 4))));
            button.setStateListAnimator(null);
            button.setMinWidth(0);
            button.setMinimumWidth(0);
            button.setPadding(0, 0, 0, 0);
            button.setTextSize(20);
            button.setTextColor(foreground);
            button.setContentDescription(names[i]);
            swatches[i] = button;
            String value = values[i];
            button.setOnClickListener(view -> hex.setText(value));
            colours.addView(button, new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
        }
        presets.addView(colours, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams presetParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        presetParams.setMargins(0, dp(context, 12), 0, dp(context, 16));
        layout.addView(presets, presetParams);
        LinearLayout opacityHeading = new LinearLayout(dialogContext);
        TextView opacityTitle = new TextView(dialogContext);
        opacityTitle.setText("Opacity");
        EvieAppearance.text(opacityTitle, 14, true);
        opacityHeading.addView(opacityTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView opacityLabel = new TextView(dialogContext);
        EvieAppearance.text(opacityLabel, 14, false);
        opacityHeading.addView(opacityLabel);
        layout.addView(opacityHeading);
        SeekBar opacity = new SeekBar(dialogContext);
        opacity.setContentDescription("Folder opacity");
        opacity.setMax(100);
        opacity.setProgress(Math.round(Color.alpha(initial) * 100f / 255));
        layout.addView(opacity, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 48)));
        Button reset = new Button(dialogContext, null, android.R.attr.buttonBarButtonStyle);
        reset.setText("Reset to default");
        reset.setAllCaps(false);
        layout.addView(reset, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 48)));
        Runnable update = () -> {
            opacityLabel.setText(opacity.getProgress() + "%");
            String value = hex.getText().toString().trim();
            for (int i = 0; i < swatches.length; i++) {
                boolean selected = values[i].equalsIgnoreCase(value);
                swatches[i].setSelected(selected);
                swatches[i].setText(selected ? "\u2713" : "");
            }
            Integer colour = colour(hex, opacity, false);
            if (colour != null) {
                preview.setImageResource(shape);
                tint(preview, colour);
            }
        };
        hex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) { update.run(); }
            @Override public void afterTextChanged(Editable value) {}
        });
        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean user) { update.run(); }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        update.run();
        ScrollView scroll = new ScrollView(dialogContext);
        scroll.addView(layout);
        AlertDialog dialog = builder.setTitle("Folder icon colour").setView(scroll)
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        reset.setOnClickListener(view -> {
            if (EvieAppearance.save(context, EvieAppearance.preferences(context).edit().remove(COLOUR))) {
                refresh.run();
                EvieAppearance.reload(context);
                dialog.dismiss();
            }
        });
        dialog.setOnShowListener(ignored -> dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(view -> {
            Integer colour = colour(hex, opacity, true);
            if (colour != null && EvieAppearance.save(context,
                    EvieAppearance.preferences(context).edit().putInt(COLOUR, colour))) {
                refresh.run();
                EvieAppearance.reload(context);
                dialog.dismiss();
            }
        }));
        dialog.show();
    }

    private static int defaultColour(BitmapDrawable drawable) {
        Bitmap bitmap = drawable.getBitmap();
        int[] pixels = new int[bitmap.getWidth() * bitmap.getHeight()];
        bitmap.getPixels(pixels, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        int alpha = 0;
        for (int pixel : pixels) alpha = Math.max(alpha, Color.alpha(pixel));
        return (alpha << 24) | 0x00ffffff;
    }

    private static Integer colour(EditText hex, SeekBar opacity, boolean reportError) {
        String value = hex.getText().toString().trim();
        if (!value.matches("[0-9a-fA-F]{6}")) {
            if (reportError) hex.setError("Enter six hexadecimal digits, for example 4285F4.");
            return null;
        }
        hex.setError(null);
        int alpha = (opacity.getProgress() * 255 + 50) / 100;
        return (alpha << 24) | Integer.parseInt(value, 16);
    }
}
