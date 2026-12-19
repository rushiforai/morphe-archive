package local.privatecar;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import static local.privatecar.Render.*;
import static org.ungoogled.waze.WazePromptEditor.*;

@SuppressWarnings("deprecation")
public final class CarDialog extends DialogFragment {
    private static final String TAG = "local.privatecar.editor";
    private static final int PICK_OBJ = 41, PICK_PNG = 42;
    private static final ExecutorService imports = Executors.newSingleThreadExecutor();
    private TextView mesh, texture, status;
    private Switch enabled;
    private Button objButton, pngButton;
    private boolean busy, updating;

    public static void bind(View row) {
        row.setOnClickListener(v -> {
            Context c = v.getContext();
            while (c instanceof ContextWrapper && !(c instanceof Activity)) {
                Context base = ((ContextWrapper)c).getBaseContext();
                if (base == c) return;
                c = base;
            }
            if (!(c instanceof Activity)) return;
            Activity a = (Activity)c;
            FragmentManager fm = a.getFragmentManager();
            if (!a.isDestroyed() && !a.isFinishing() && !fm.isStateSaved() && fm.findFragmentByTag(TAG) == null)
                new CarDialog().show(fm, TAG);
        });
    }

    @Override public Dialog onCreateDialog(Bundle saved) {
        boolean dark = (getResources().getConfiguration().uiMode &
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), dark ?
                android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
        Context c = builder.getContext();
        LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20*c.getResources().getDisplayMetrics().density);
        body.setPadding(pad, pad/2, pad, 0);
        SharedPreferences p = prefs(c);
        enabled = new Switch(c);
        enabled.setThumbTintList(controlTint(c));
        enabled.setTrackTintList(trackTint(c));
        enabled.setText("Use custom car");
        enabled.setTextSize(17);
        enabled.setMinHeight(pad*5/2);
        body.addView(enabled);
        status = text(body);
        objButton = picker(body, "Choose OBJ", PICK_OBJ);
        mesh = text(body);
        pngButton = picker(body, "Choose PNG", PICK_PNG);
        texture = text(body);
        TextView label = text(body);
        label.setPadding(0, pad, 0, 0);
        label.setText("Car size (%)");
        EditText size = new EditText(c);
        size.setBackgroundTintList(controlTint(c));
        size.setId(View.generateViewId());
        label.setLabelFor(size.getId());
        size.setSingleLine();
        size.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
        size.setRawInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        size.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        size.setText(percent(p));
        size.setSelectAllOnFocus(true);
        body.addView(size);
        text(body).setText("Use a UV-mapped OBJ with Z up and the front facing +Y. A replacement PNG must match its UV layout.");
        update();
        enabled.setOnCheckedChangeListener((v, on) -> {
            if (updating) return;
            p.edit().putBoolean("enabled", on).apply();
            refresh();
        });
        ScrollView scroll = new ScrollView(c);
        scroll.addView(body);
        AlertDialog dialog = builder.setTitle("Override car icon").setView(scroll).setPositiveButton("Done", null).create();
        View.OnClickListener save = v -> {
            String value = size.getText().toString().trim().replace(',', '.');
            if (!Float.isFinite(CarSize.scale(value))) {
                size.requestFocus();
                size.setError("Enter a positive percentage, such as 100 or 12.5");
                return;
            }
            if (!value.equals(percent(p))) {
                p.edit().putString("sizePercent", value).apply();
                if (enabled.isChecked()) refresh();
            }
            dismiss();
        };
        dialog.setOnShowListener(ignored -> {
            tintActions(dialog);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(save);
        });
        size.setOnEditorActionListener((v, action, event) -> {
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_DONE) return false;
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            return true;
        });
        return dialog;
    }

    private TextView text(LinearLayout body) {
        TextView v = new TextView(body.getContext());
        body.addView(v);
        return v;
    }

    private Button picker(LinearLayout body, String title, int code) {
        Button button = new Button(body.getContext());
        button.setTextColor(controlTint(body.getContext()));
        button.setBackgroundTintList(trackTint(body.getContext()));
        button.setText(title);
        button.setAllCaps(false);
        button.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(code == PICK_OBJ ? "*/*" : "image/png");
            try { startActivityForResult(intent, code); }
            catch (ActivityNotFoundException e) { status.setText("No document picker available"); }
        });
        body.addView(button);
        return button;
    }

    private void update() {
        Context c = getActivity();
        SharedPreferences p = prefs(c);
        boolean hasModel = available(c, MODEL), hasTexture = available(c, TEXTURE);
        boolean ready = hasModel && hasTexture;
        updating = true;
        enabled.setChecked(ready && p.getBoolean("enabled", false));
        updating = false;
        enabled.setEnabled(ready && !busy);
        objButton.setEnabled(!busy);
        pngButton.setEnabled(!busy);
        mesh.setText(hasModel ? p.getString("objLabel", "Model") : "No model selected");
        texture.setText(hasTexture ? p.getString("pngLabel", "Texture") : "No texture selected");
        status.setText(busy ? "Importing…" : ready ? "Switch off to use your Waze selection." : "Choose both files to enable the override.");
    }

    @Override public void onResume() {
        super.onResume();
        if (mesh != null) update();
    }

    @Override public void onActivityResult(int code, int result, Intent intent) {
        if (result != Activity.RESULT_OK || intent == null || intent.getData() == null ||
                (code != PICK_OBJ && code != PICK_PNG)) return;
        Context app = getActivity().getApplicationContext();
        Uri uri = intent.getData();
        busy = true;
        update();
        imports.execute(() -> {
            String error = null;
            try { store(app, uri, code == PICK_OBJ ? MODEL : TEXTURE); }
            catch (NumberFormatException e) { error = "Invalid OBJ number or face index"; }
            catch (IOException e) { error = e.getMessage() == null ? "Cannot read file" : e.getMessage(); }
            catch (RuntimeException e) { error = "Could not import this file"; }
            String message = error;
            new Handler(Looper.getMainLooper()).post(() -> {
                busy = false;
                if (message == null) {
                    if (prefs(app).getBoolean("enabled", false)) refresh();
                } else Toast.makeText(app, message, Toast.LENGTH_LONG).show();
                if (isAdded() && mesh != null) update();
            });
        });
    }

    private static void store(Context c, Uri uri, String type) throws IOException {
        ContentResolver resolver = c.getContentResolver();
        boolean model = MODEL.equals(type);
        String label = model ? "Selected OBJ" : "Selected PNG";
        try (Cursor cursor = resolver.query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst() && !cursor.isNull(0)) label = cursor.getString(0);
        } catch (RuntimeException ignored) { /* Display names are optional. */ }
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        try (InputStream input = resolver.openInputStream(uri)) {
            if (input == null) throw new IOException("File unavailable");
            byte[] buf = new byte[16384];
            int n;
            while ((n = input.read(buf)) != -1) {
                if (data.size()+n > 8*1024*1024) throw new IOException("Choose a file up to 8 MiB");
                data.write(buf, 0, n);
            }
        }
        CarFiles assets = files(c);
        File dir = assets.storage;
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Cannot create car directory");
        String id = "pc_" + UUID.randomUUID().toString().replace("-", "");
        File file = new File(dir, id + (model ? "_model.obj" : "_texture_normal.png"));
        boolean saved = false;
        try {
            try (FileOutputStream out = new FileOutputStream(file)) {
                if (model) new Mesh().convert(data.toByteArray(), out);
                else png(data.toByteArray(), out);
                out.getFD().sync();
            }
            assets.prepare(file.getName());
            SharedPreferences p = prefs(c);
            String old = p.getString(type, "");
            String previous = p.getString(type+"Previous", "");
            // Publish only a complete file. Retain the previous generation for queued native work.
            saved = p.edit().putString(type, file.getName()).putString(type+"Label", label)
                    .putString(type+"Previous", old).commit();
            if (!saved) throw new IOException("Could not save car preferences");
            assets.remove(previous);
        } finally {
            if (!saved) assets.remove(file.getName());
        }
    }

    private static void png(byte[] bytes, OutputStream out) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (!"image/png".equals(options.outMimeType) || options.outWidth < 1 || options.outHeight < 1 ||
                options.outWidth > 2048 || options.outHeight > 2048)
            throw new IOException("Choose a PNG up to 2048 × 2048");
        Bitmap image = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (image == null) throw new IOException("Cannot decode PNG");
        try {
            if (!image.compress(Bitmap.CompressFormat.PNG, 100, out)) throw new IOException("Cannot save PNG");
        } finally { image.recycle(); }
    }
}
