package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.tools.AttachmentTools;
import fr.josselinonduty.snapchat.tools.CameraPresets;
import fr.josselinonduty.snapchat.tools.ImageEditor;
import fr.josselinonduty.snapchat.tools.PhotoDraftStore;

/**
 * Native photo Snap composer: pick from gallery or take a photo with the camera, preview with a
 * client-side filter (or Original), then hand the image to Snapchat's own ACTION_SEND image
 * handler where Snapchat's native editor (lenses/filters) and Send To picker finish the Snap.
 */
public final class PhotoSnapActivity extends Activity {
    private static final int REQ_PICK = 2101;
    private static final int REQ_CAPTURE = 2102;
    private static final int MAX_EDGE = 1440;

    private static final String[] FILTER_NAMES = fr.josselinonduty.snapchat.tools.CameraPresets.NAMES;
    private static final float[][] MATRICES = {
            null,
            {1.08f, 0f, 0f, 0f, 8f, 0f, 1.02f, 0f, 0f, 2f, 0f, 0f, 0.90f, 0f, 0f, 0f, 0f, 0f, 1f, 0f},
            {0.92f, 0f, 0f, 0f, 0f, 0f, 1.00f, 0f, 0f, 0f, 0f, 0f, 1.10f, 0f, 4f, 0f, 0f, 0f, 1f, 0f},
            {0.213f, 0.715f, 0.072f, 0f, 0f, 0.213f, 0.715f, 0.072f, 0f, 0f, 0.213f, 0.715f, 0.072f, 0f, 0f, 0f, 0f, 0f, 1f, 0f},
            {0.393f, 0.769f, 0.189f, 0f, 0f, 0.349f, 0.686f, 0.168f, 0f, 0f, 0.272f, 0.534f, 0.131f, 0f, 0f, 0f, 0f, 0f, 1f, 0f},
            {1.315f, -0.286f, -0.029f, 0f, 0f, -0.085f, 1.114f, -0.029f, 0f, 0f, -0.085f, -0.286f, 1.371f, 0f, 0f, 0f, 0f, 0f, 1f, 0f},
            {0.78f, 0f, 0f, 0f, 0f, 0f, 0.88f, 0f, 0f, 0f, 0f, 0f, 1.08f, 0f, 6f, 0f, 0f, 0f, 1f, 0f}
    };

    private ImageView preview;
    private TextView hint;
    private TextView status;
    private TextView sendButton;
    private final List<TextView> filterChips = new ArrayList<>();
    private Bitmap sourceBitmap;
    private Uri captureUri;
    private int filterIndex = 0;
    private CheckBox compressBox;
    private CheckBox neutralBox;
    private AttachmentTools.SourceInfo sourceInfo = new AttachmentTools.SourceInfo();
    private long originalEstimate = -1L;
    private long compressedEstimate = -1L;
    private ImageEditor.Session editSession;
    private CheckBox fullQualityBox;
    private Uri currentUri;
    private boolean fullQualityFallback = false;
    private String draftCaption = "";
    private boolean draftRecoveryPending = false;
    private boolean recoveredDraft = false;
    private boolean suppressDraftSave = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Window w = getWindow();
            if (w != null) w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(BC.bg()));
        } catch (Throwable ignored) {
        }
        setContentView(build());
        updateChips();
        updatePreview();
        try {
            Uri open = null;
            Intent it = getIntent();
            if (it != null) {
                String extra = it.getStringExtra("chapchap_image_uri");
                if (extra != null && !extra.isEmpty()) open = Uri.parse(extra);
                if (open == null && it.getData() != null) open = it.getData();
                if (open == null) {
                    Object stream = it.getParcelableExtra(Intent.EXTRA_STREAM);
                    if (stream instanceof Uri) open = (Uri) stream;
                }
            }
            if (open != null) loadUri(open);
            else maybeOfferDraftRecovery();
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveDraftIfNeeded();
    }

    private void maybeOfferDraftRecovery() {
        if (currentUri != null) return;
        final PhotoDraftStore.Draft draft = PhotoDraftStore.loadMeta(this);
        if (draft == null) return;
        draftRecoveryPending = true;
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Recover unsent photo draft?"))
                .setMessage(PhotoDraftStore.describe(draft) + Loc.t("\n\nRecovering restores the edited copy, caption and filter. Nothing is sent; review the audience before sending."))
                .setCancelable(false)
                .setPositiveButton(Loc.t("Recover"), (d, w) -> recoverDraft(draft))
                .setNegativeButton(Loc.t("Discard"), (d, w) -> {
                    PhotoDraftStore.clear(this);
                    draftRecoveryPending = false;
                    toast("Draft discarded");
                })
                .show();
    }

    private void recoverDraft(PhotoDraftStore.Draft draft) {
        draftRecoveryPending = false;
        Bitmap bmp = PhotoDraftStore.loadBitmap(this);
        if (bmp == null) {
            PhotoDraftStore.clear(this);
            toast("Draft image unavailable");
            return;
        }
        try {
            if (editSession != null) editSession.close();
        } catch (Throwable ignored) {
        }
        sourceBitmap = bmp;
        editSession = new ImageEditor.Session(bmp);
        filterIndex = CameraPresets.clamp(draft.filterIndex);
        draftCaption = draft.caption == null ? "" : draft.caption;
        recoveredDraft = true;
        currentUri = null;
        sourceInfo = new AttachmentTools.SourceInfo();
        sourceInfo.displayName = "recovered_draft.png";
        sourceInfo.size = PhotoDraftStore.imageFile(this).length();
        fullQualityFallback = false;
        originalEstimate = AttachmentTools.estimateJpegBytes(bmp, 92);
        compressedEstimate = AttachmentTools.estimateJpegBytes(bmp, 72);
        updateChips();
        updatePreview();
        updateAttachmentStatus();
        toast("Draft recovered; review audience before sending");
    }

    private void saveDraftIfNeeded() {
        if (draftRecoveryPending || suppressDraftSave) return;
        if (sourceBitmap == null || editSession == null) return;
        try {
            boolean hasEdits = editSession.undoDepth() > 0 || filterIndex != 0 || !draftCaption.isEmpty();
            if (!hasEdits) {
                if (recoveredDraft) PhotoDraftStore.clear(this);
                return;
            }
            PhotoDraftStore.Draft d = new PhotoDraftStore.Draft();
            d.caption = draftCaption;
            d.filterIndex = filterIndex;
            d.editDepth = editSession.undoDepth();
            Bitmap cur = editSession.current();
            d.width = cur.getWidth();
            d.height = cur.getHeight();
            d.savedAt = System.currentTimeMillis();
            d.sourceUri = currentUri == null ? "" : currentUri.toString();
            PhotoDraftStore.save(this, cur, d);
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        try { if (editSession != null) editSession.close(); } catch (Throwable ignored) {}
        super.onDestroy();
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private View build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BC.bg());
        LinearLayout col = BC.vertical(this);
        col.setPadding((int) dp(14f), (int) (BC.statusBar(this) + dp(8f)), (int) dp(14f), (int) (BC.navBar(this) + dp(10f)));

        LinearLayout header = BC.horizontal(this);
        TextView title = BC.text(this, "Photo Snap", 22f, BC.text(), true);
        header.addView(title, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = BC.text(this, "\u00D7", 24f, BC.text(), true);
        close.setGravity(Gravity.CENTER);
        close.setBackground(BC.pressable(BC.round(BC.chip(), BC.dpf(this, 19f)), BC.alpha(BC.accent(this), 0.2f)));
        close.setClickable(true);
        close.setOnClickListener(v -> finish());
        header.addView(close, BC.lp(BC.dp(this, 38f), BC.dp(this, 38f)));
        col.addView(header);

        TextView sub = BC.text(this, "Pick or take a photo, apply a filter or keep it original, then send through Snapchat's native photo editor.", 12.5f, BC.dim());
        sub.setPadding(0, BC.dp(this, 5f), 0, BC.dp(this, 8f));
        col.addView(sub);

        FrameLayout card = new FrameLayout(this);
        card.setBackground(BC.round(BC.card(), BC.dpf(this, 20f), BC.stroke(), BC.dpf(this, 1f)));
        card.setClipToOutline(true);
        preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackgroundColor(0xFF000000);
        card.addView(preview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        hint = BC.text(this, "No photo selected", 14f, BC.faint(), false);
        hint.setGravity(Gravity.CENTER);
        card.addView(hint, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        LinearLayout.LayoutParams cardLp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        cardLp.bottomMargin = BC.dp(this, 10f);
        col.addView(card, cardLp);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = BC.horizontal(this);
        TextView compareChip = BC.text(this, "Compare", 13f, BC.accent(this), true);
        compareChip.setGravity(Gravity.CENTER);
        compareChip.setPadding(BC.dp(this, 14f), BC.dp(this, 9f), BC.dp(this, 14f), BC.dp(this, 9f));
        compareChip.setClickable(true);
        compareChip.setBackground(BC.pressable(BC.round(BC.card(), BC.dpf(this, 16f), BC.accent(this), BC.dpf(this, 1f)), BC.alpha(BC.accent(this), 0.2f)));
        compareChip.setOnClickListener(v -> showPresetCompare());
        chips.addView(compareChip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(this, 8f), 0));
        for (int i = 0; i < FILTER_NAMES.length; i++) {
            final int idx = i;
            TextView chip = BC.text(this, FILTER_NAMES[i], 13f, BC.text(), true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(BC.dp(this, 14f), BC.dp(this, 9f), BC.dp(this, 14f), BC.dp(this, 9f));
            chip.setClickable(true);
            chip.setOnClickListener(v -> {
                filterIndex = idx;
                updateChips();
                updatePreview();
            });
            filterChips.add(chip);
            chips.addView(chip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(this, 8f), 0));
        }
        scroll.addView(chips);
        col.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout attachOpts = BC.horizontal(this);
        compressBox = new CheckBox(this);
        compressBox.setText(Loc.t("Compressed copy"));
        compressBox.setTextColor(BC.dim());
        compressBox.setTextSize(12f);
        compressBox.setChecked(Prefs.getBool(Prefs.BC_ATTACH_COMPRESS, false));
        compressBox.setOnCheckedChangeListener((v, checked) -> {
            Prefs.setBool(Prefs.BC_ATTACH_COMPRESS, checked);
            updateAttachmentStatus();
        });
        neutralBox = new CheckBox(this);
        neutralBox.setText(Loc.t("Neutral upload name"));
        neutralBox.setTextColor(BC.dim());
        neutralBox.setTextSize(12f);
        neutralBox.setChecked(Prefs.getBool(Prefs.BC_PRIVATE_UPLOAD_NAME, false));
        neutralBox.setOnCheckedChangeListener((v, checked) -> {
            Prefs.setBool(Prefs.BC_PRIVATE_UPLOAD_NAME, checked);
            updateAttachmentStatus();
        });
        attachOpts.addView(compressBox, BC.margins(BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 0, 0, BC.dp(this, 4f), 0));
        attachOpts.addView(neutralBox);
        col.addView(attachOpts);
        fullQualityBox = new CheckBox(this);
        fullQualityBox.setText(Loc.t("Full-quality original (higher memory/data use)"));
        fullQualityBox.setTextColor(BC.dim());
        fullQualityBox.setTextSize(12f);
        fullQualityBox.setChecked(Prefs.getBool(Prefs.BC_FULL_QUALITY, false));
        fullQualityBox.setOnCheckedChangeListener((v, checked) -> {
            Prefs.setBool(Prefs.BC_FULL_QUALITY, checked);
            fullQualityFallback = false;
            if (currentUri != null) loadUri(currentUri);
            else updateAttachmentStatus();
        });
        col.addView(fullQualityBox);
        TextView qualityWarn = BC.text(this, AttachmentTools.fullQualityWarning(), 10.5f, BC.faint(), false);
        qualityWarn.setPadding(0, 0, 0, BC.dp(this, 2f));
        col.addView(qualityWarn);

        HorizontalScrollView editScroll = new HorizontalScrollView(this);
        editScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout editRow = BC.horizontal(this);
        editRow.setPadding(0, BC.dp(this, 6f), 0, 0);
        String[] editLabels = {"Rotate R", "Rotate L", "Crop 1:1", "Crop 4:3", "Text", "Rect", "Circle", "Mosaic", "Undo", "Reset", "Caption"};
        for (int i = 0; i < editLabels.length; i++) {
            final int action = i;
            TextView chip = chipButton(editLabels[i], false);
            chip.setTextSize(12f);
            chip.setPadding(BC.dp(this, 10f), 0, BC.dp(this, 10f), 0);
            chip.setOnClickListener(v -> onEditAction(action));
            editRow.addView(chip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(this, 36f)), 0, 0, BC.dp(this, 6f), 0));
        }
        editScroll.addView(editRow);
        col.addView(editScroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout actions = BC.horizontal(this);
        TextView pick = chipButton("Pick from gallery", false);
        pick.setOnClickListener(v -> pickFromGallery());
        TextView capture = chipButton("Take photo", false);
        capture.setOnClickListener(v -> takePhoto());
        actions.addView(pick, BC.margins(BC.lp(0, BC.dp(this, 42f), 1f), 0, BC.dp(this, 10f), BC.dp(this, 8f), 0));
        actions.addView(capture, BC.margins(BC.lp(0, BC.dp(this, 42f), 1f), 0, BC.dp(this, 10f), 0, 0));
        col.addView(actions);

        sendButton = chipButton("Send to Snapchat", true);
        sendButton.setAlpha(0.45f);
        sendButton.setOnClickListener(v -> sendToSnapchat());
        col.addView(sendButton, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(this, 46f)));

        status = BC.text(this, "Original uses Snapchat's own filters next; any chip above is applied before handoff.", 11.5f, BC.faint(), false);
        status.setPadding(0, BC.dp(this, 8f), 0, 0);
        col.addView(status);

        root.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    private TextView chipButton(String label, boolean primary) {
        int accent = BC.accent(this);
        TextView tv = BC.text(this, label, 14f, primary ? BC.onAccent(this) : BC.text(), true);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setPadding(BC.dp(this, 12f), 0, BC.dp(this, 12f), 0);
        tv.setBackground(primary
                ? BC.pressable(BC.round(accent, BC.dpf(this, 14f)), BC.alpha(0xFFFFFFFF, 0.18f))
                : BC.pressable(BC.round(BC.card(), BC.dpf(this, 14f), BC.stroke(), BC.dpf(this, 1f)), BC.alpha(accent, 0.18f)));
        tv.setClickable(true);
        return tv;
    }

    private void updateChips() {
        int accent = BC.accent(this);
        for (int i = 0; i < filterChips.size(); i++) {
            TextView chip = filterChips.get(i);
            boolean sel = i == filterIndex;
            chip.setTextColor(sel ? BC.onAccent(this) : BC.text());
            chip.setBackground(BC.round(sel ? accent : BC.card(), BC.dpf(this, 16f), BC.stroke(), BC.dpf(this, 1f)));
        }
    }

    private ColorFilter filterFor(int idx) {
        float[] m = (idx >= 0 && idx < MATRICES.length) ? MATRICES[idx] : null;
        return m == null ? null : new ColorMatrixColorFilter(new ColorMatrix(m));
    }

    private void updatePreview() {
        if (preview == null) return;
        if (sourceBitmap == null) {
            preview.setImageDrawable(null);
            hint.setVisibility(View.VISIBLE);
            if (sendButton != null) sendButton.setAlpha(0.45f);
            return;
        }
        hint.setVisibility(View.GONE);
        preview.setImageBitmap(displayBitmap());
        preview.setColorFilter(filterFor(filterIndex));
        if (sendButton != null) sendButton.setAlpha(1f);
    }

    private void pickFromGallery() {
        try {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            i.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            suppressDraftSave = true;
            startActivityForResult(i, REQ_PICK);
        } catch (Throwable t) {
            suppressDraftSave = false;
            try {
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.setType("image/*");
                i.addCategory(Intent.CATEGORY_OPENABLE);
                suppressDraftSave = true;
                startActivityForResult(i, REQ_PICK);
            } catch (Throwable t2) {
                toast("No gallery picker available");
            }
        }
    }

    private void takePhoto() {
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Images.Media.DISPLAY_NAME, "SnapTweaks_capture_" + System.currentTimeMillis() + ".jpg");
            v.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            captureUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            if (captureUri == null) {
                toast("Could not create capture file");
                return;
            }
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            i.putExtra(MediaStore.EXTRA_OUTPUT, captureUri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            suppressDraftSave = true;
            startActivityForResult(i, REQ_CAPTURE);
        } catch (Throwable t) {
            toast("Camera unavailable: " + t.getClass().getSimpleName());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK || requestCode == REQ_CAPTURE) suppressDraftSave = false;
        try {
            Uri uri = null;
            if (requestCode == REQ_PICK && resultCode == RESULT_OK && data != null) uri = data.getData();
            else if (requestCode == REQ_CAPTURE && resultCode == RESULT_OK) uri = captureUri;
            if (uri != null) loadUri(uri);
        } catch (Throwable t) {
            if (status != null) status.setText(Loc.t("Load failed: ") + t.getClass().getSimpleName());
        }
    }

    private void loadUri(Uri uri) {
        currentUri = uri;
        try {
            boolean wantFull = fullQualityBox != null && fullQualityBox.isChecked();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    toast("Could not open image");
                    return;
                }
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            int sample = AttachmentTools.sampleSizeFor(maxDim, MAX_EDGE, wantFull);
            Bitmap bmp = null;
            boolean fallback = false;
            try {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = sample;
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    bmp = in == null ? null : BitmapFactory.decodeStream(in, null, opts);
                }
                if (bmp == null && wantFull) {
                    fallback = true;
                    BitmapFactory.Options fb = new BitmapFactory.Options();
                    fb.inSampleSize = AttachmentTools.sampleSizeFor(maxDim, MAX_EDGE, false);
                    try (InputStream in = getContentResolver().openInputStream(uri)) {
                        bmp = in == null ? null : BitmapFactory.decodeStream(in, null, fb);
                    }
                }
            } catch (OutOfMemoryError oom) {
                fallback = wantFull;
                bmp = null;
                System.gc();
                try {
                    BitmapFactory.Options fb = new BitmapFactory.Options();
                    fb.inSampleSize = AttachmentTools.sampleSizeFor(maxDim, MAX_EDGE, false);
                    try (InputStream in = getContentResolver().openInputStream(uri)) {
                        bmp = in == null ? null : BitmapFactory.decodeStream(in, null, fb);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (bmp == null) {
                toast("Unsupported image");
                return;
            }
            fullQualityFallback = wantFull && fallback;
            if (editSession != null) {
                try { editSession.close(); } catch (Throwable ignored) {}
            }
            sourceBitmap = bmp;
            editSession = new ImageEditor.Session(bmp);
            recoveredDraft = false;
            draftCaption = "";
            sourceInfo = AttachmentTools.query(this, uri);
            if (sourceInfo.size < 0) {
                try (InputStream sz = getContentResolver().openInputStream(uri)) {
                    int total = 0, n; byte[] buf = new byte[8192];
                    while ((n = sz.read(buf)) > 0) total += n;
                    sourceInfo.size = total;
                } catch (Throwable ignored) {}
            }
            originalEstimate = AttachmentTools.estimateJpegBytes(bmp, 92);
            compressedEstimate = AttachmentTools.estimateJpegBytes(bmp, 72);
            updatePreview();
            updateAttachmentStatus();
        } catch (Throwable t) {
            toast("Load failed: " + t.getClass().getSimpleName());
        }
    }

    private void showPresetCompare() {
        if (sourceBitmap == null) {
            toast("Pick or take a photo first");
            return;
        }
        final int previous = filterIndex;
        final CameraPresets.CompareState state = new CameraPresets.CompareState(previous);
        LinearLayout box = BC.vertical(this);
        box.setPadding(BC.dp(this, 16f), BC.dp(this, 6f), BC.dp(this, 16f), BC.dp(this, 6f));
        Bitmap src = displayBitmap();
        Bitmap thumb = null;
        try {
            int size = BC.dp(this, 56f);
            int min = Math.min(src.getWidth(), src.getHeight());
            int x = (src.getWidth() - min) / 2, y = (src.getHeight() - min) / 2;
            Bitmap square = Bitmap.createBitmap(src, x, y, min, min);
            thumb = Bitmap.createScaledBitmap(square, size, size, true);
            if (square != thumb && square != src) square.recycle();
        } catch (Throwable ignored) {
        }
        final Bitmap thumbFinal = thumb;
        final List<TextView> checks = new ArrayList<>();
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = BC.vertical(this);
        for (int i = 0; i < CameraPresets.NAMES.length; i++) {
            final int idx = i;
            LinearLayout row = BC.horizontal(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(BC.dp(this, 8f), BC.dp(this, 6f), BC.dp(this, 8f), BC.dp(this, 6f));
            row.setBackground(BC.pressable(BC.round(BC.card(), BC.dpf(this, 12f), BC.stroke(), BC.dpf(this, 1f)), BC.alpha(BC.accent(this), 0.16f)));
            row.setClickable(true);
            if (thumbFinal != null) {
                ImageView iv = new ImageView(this);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setImageBitmap(thumbFinal);
                iv.setColorFilter(filterFor(idx));
                row.addView(iv, BC.lp(BC.dp(this, 56f), BC.dp(this, 56f)));
            }
            LinearLayout col = BC.vertical(this);
            col.setPadding(BC.dp(this, 12f), 0, 0, 0);
            col.addView(BC.text(this, CameraPresets.NAMES[i], 14.5f, BC.text(), true));
            col.addView(BC.text(this, CameraPresets.DESCRIPTIONS[i], 11.5f, BC.dim()));
            row.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView check = BC.text(this, idx == previous ? "\u2713 Selected" : "", 11.5f, BC.accent(this), true);
            checks.add(check);
            row.addView(check);
            row.setOnClickListener(v -> {
                state.preview(idx);
                filterIndex = idx;
                updateChips();
                updatePreview();
                for (int k = 0; k < checks.size(); k++) checks.get(k).setText(k == idx ? Loc.t("\u2713 Selected") : Loc.t(""));
            });
            list.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(this, 6f)));
        }
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(this, 420f)));
        TextView hint = BC.text(this, "Preview changes show behind this dialog. Use preset keeps it; Cancel restores " + CameraPresets.NAMES[previous] + ".", 11f, BC.dim());
        hint.setPadding(0, BC.dp(this, 6f), 0, 0);
        box.addView(hint);
        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Compare camera presets"))
                .setView(box)
                .setPositiveButton(Loc.t("Use preset"), (d, w) -> {
                    state.commit();
                    filterIndex = state.previewIndex();
                    updateChips();
                    updatePreview();
                    toast("Preset: " + CameraPresets.NAMES[filterIndex]);
                })
                .setNegativeButton(Loc.t("Cancel"), (d, w) -> {
                    filterIndex = state.cancel();
                    updateChips();
                    updatePreview();
                })
                .setOnCancelListener(d -> {
                    filterIndex = state.cancel();
                    updateChips();
                    updatePreview();
                })
                .create();
        dialog.setOnDismissListener(d -> {
            if (thumbFinal != null && !thumbFinal.isRecycled()) {
                try { thumbFinal.recycle(); } catch (Throwable ignored) {}
            }
        });
        dialog.show();
    }

    private Bitmap displayBitmap() {
        if (editSession != null && editSession.current() != null) return editSession.current();
        return sourceBitmap;
    }

    private void onEditAction(int action) {
        if (sourceBitmap == null || editSession == null) {
            toast("Pick or take a photo first");
            return;
        }
        try {
            Bitmap cur = editSession.current();
            if (action == 0) applyEdit(ImageEditor.rotate90(cur, true));
            else if (action == 1) applyEdit(ImageEditor.rotate90(cur, false));
            else if (action == 2) applyEdit(ImageEditor.cropCenter(cur, 1, 1));
            else if (action == 3) applyEdit(ImageEditor.cropCenter(cur, 4, 3));
            else if (action == 4) askEditorText();
            else if (action == 5) applyEdit(ImageEditor.addShape(cur, false, new RectF(0.08f, 0.08f, 0.45f, 0.35f), 0xFFFFFC00, 0.012f));
            else if (action == 6) applyEdit(ImageEditor.addShape(cur, true, new RectF(0.55f, 0.12f, 0.92f, 0.55f), 0xFFFFFC00, 0.012f));
            else if (action == 7) applyEdit(ImageEditor.mosaicBlur(cur, new RectF(0.28f, 0.34f, 0.72f, 0.66f), 18));
            else if (action == 8) {
                if (!editSession.canUndo()) { toast("Nothing to undo"); return; }
                editSession.undo();
                updatePreview();
                updateAttachmentStatus();
            } else if (action == 9) {
                editSession.reset();
                draftCaption = "";
                recoveredDraft = false;
                updatePreview();
                updateAttachmentStatus();
                toast("Edits cleared; original preserved");
            } else if (action == 10) {
                askCaption();
            }
        } catch (Throwable t) {
            toast("Edit failed: " + t.getClass().getSimpleName());
        }
    }

    private void askEditorText() {
        final EditText input = new EditText(this);
        input.setHint(Loc.t("Text overlay"));
        input.setSingleLine(true);
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Add text"))
                .setView(input)
                .setPositiveButton(Loc.t("Add"), (d, w) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty()) return;
                    if (editSession != null) applyEdit(ImageEditor.addText(editSession.current(), text, 0.5f, 0.78f, 0xFFFFFFFF, 0.09f));
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void askCaption() {
        final EditText input = new EditText(this);
        input.setHint(Loc.t("Caption overlay"));
        input.setSingleLine(true);
        input.setText(draftCaption == null ? Loc.t("") : draftCaption);
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Caption for this draft"))
                .setView(input)
                .setPositiveButton(Loc.t("Add caption"), (d, w) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty()) return;
                    draftCaption = text;
                    if (editSession != null) applyEdit(ImageEditor.addText(editSession.current(), text, 0.5f, 0.90f, 0xFFFFFFFF, 0.075f));
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void applyEdit(Bitmap next) {
        if (editSession == null || next == null) {
            toast("Edit unavailable");
            return;
        }
        Bitmap before = editSession.current();
        editSession.apply(next);
        if (editSession.current() == before) {
            if (next != before && next != sourceBitmap && !next.isRecycled()) {
                try { next.recycle(); } catch (Throwable ignored) {}
            }
            toast("No change");
            return;
        }
        updatePreview();
        updateAttachmentStatus();
    }

    private Bitmap applyFilter(Bitmap src, int idx) {
        ColorFilter cf = filterFor(idx);
        if (src == null || cf == null) return src;
        try {
            Bitmap out = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
            p.setColorFilter(cf);
            canvas.drawBitmap(src, 0f, 0f, p);
            return out;
        } catch (Throwable t) {
            return src;
        }
    }

    private void updateAttachmentStatus() {
        try {
            if (status == null) return;
            if (sourceBitmap == null) {
                status.setText(Loc.t("Original uses Snapchat's own filters next; any chip above is applied before handoff."));
                return;
            }
            boolean comp = compressBox != null && compressBox.isChecked();
            boolean neutral = neutralBox != null && neutralBox.isChecked();
            Bitmap shown = displayBitmap();
            boolean full = fullQualityBox != null && fullQualityBox.isChecked();
            String quality = AttachmentTools.fullQualityLabel(full, fullQualityFallback,
                    sourceBitmap.getWidth(), sourceBitmap.getHeight());
            String editInfo = editSession != null && editSession.undoDepth() > 0
                    ? (" \u00B7 edited " + shown.getWidth() + " x " + shown.getHeight()
                       + " \u00B7 undo " + editSession.undoDepth() + " \u00B7 original preserved")
                    : "";
            status.setText((recoveredDraft ? "Recovered draft \u00B7 review audience before sending \u00B7 " : "Loaded ")
                    + AttachmentTools.sizeLabel(sourceInfo.size) + Loc.t(" \u00B7 ") + quality + editInfo
                    + (draftCaption != null && !draftCaption.isEmpty() ? " \u00B7 caption: " + draftCaption : "")
                    + Loc.t(" \u00B7 copy: ") + AttachmentTools.sizeLabel(comp ? compressedEstimate : originalEstimate)
                    + Loc.t(" (") + (comp ? "compressed q72" : "original q92") + Loc.t(")")
                    + Loc.t(" \u00B7 name: ") + (neutral ? "neutral" : "default")
                    + Loc.t(" \u00B7 Snapchat's editor opens next."));
        } catch (Throwable ignored) {
        }
    }

    private void sendToSnapchat() {
        if (sourceBitmap == null) {
            toast("Pick or take a photo first");
            return;
        }
        try {
            Bitmap base = editSession != null ? editSession.current() : sourceBitmap;
            Bitmap out = applyFilter(base, filterIndex);
            boolean useComp = compressBox != null && compressBox.isChecked();
            long stamp = System.currentTimeMillis();
            String name = (neutralBox != null && neutralBox.isChecked())
                    ? AttachmentTools.neutralName(sourceInfo.displayName, stamp)
                    : "ChapChap_snap_" + stamp + ".jpg";
            java.io.File file = new java.io.File(SnapFilesProvider.dir(this), name);
            boolean written;
            try (OutputStream os = new java.io.FileOutputStream(file)) {
                written = out.compress(Bitmap.CompressFormat.JPEG, useComp ? 72 : 92, os);
            }
            if (!written || file.length() <= 0) {
                // Failed conversion keeps the draft intact; fall back to original quality copy.
                try (OutputStream os = new java.io.FileOutputStream(file)) {
                    out.compress(Bitmap.CompressFormat.JPEG, 92, os);
                }
                if (status != null) status.setText(Loc.t("Compression failed; kept original draft quality."));
            }
            android.util.Log.i("SnapTweaksAttach", "saved name=" + name + " quality=" + ((useComp && written) ? 72 : 92)
                    + " bytes=" + file.length() + " neutral=" + (neutralBox != null && neutralBox.isChecked())
                    + " source=" + sourceInfo.displayName + " sourceSize=" + sourceInfo.size
                    + " dims=" + sourceBitmap.getWidth() + "x" + sourceBitmap.getHeight()
                    + " estQ92=" + originalEstimate + " estQ72=" + compressedEstimate);
            if (out != sourceBitmap && out != base) {
                try {
                    out.recycle();
                } catch (Throwable ignored) {
                }
            }
            Uri outUri = SnapFilesProvider.uriFor(name);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/jpeg");
            share.putExtra(Intent.EXTRA_STREAM, outUri);
            share.setClipData(android.content.ClipData.newUri(getContentResolver(), "Snap", outUri));
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            // MainActivity is singleTask and only treats a fresh launch intent as a share; clearing
            // the task makes the system create a new MainActivity with ACTION_SEND instead of just
            // resuming the old hub screen.
            share.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            share.setPackage(getPackageName());
            suppressDraftSave = true;
            PhotoDraftStore.clear(this);
            draftCaption = "";
            recoveredDraft = false;
            if (status != null) status.setText(Loc.t("Saved ") + name + Loc.t(" (") + AttachmentTools.formatBytes(file.length()) + Loc.t(") \u00B7 opening Snapchat's photo editor\u2026"));
            try {
                startActivity(share);
            } catch (Throwable inner) {
                Intent chooser = Intent.createChooser(share, "Open in Snapchat");
                chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(chooser);
            }
        } catch (Throwable t) {
            toast("Send failed: " + t.getClass().getSimpleName());
        }
    }

    private void toast(String s) {
        try {
            Toast.makeText(this, Loc.t(s), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }
}
