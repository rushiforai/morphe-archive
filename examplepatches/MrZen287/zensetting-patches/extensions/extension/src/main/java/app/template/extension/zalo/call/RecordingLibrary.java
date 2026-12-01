package app.template.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RecordingLibrary {
    private static final String TAG = "zensetting_recordings";
    private static final java.util.concurrent.ExecutorService IO =
        java.util.concurrent.Executors.newSingleThreadExecutor();
    private RecordingLibrary() {}

    static String prefix(String peerId) {
        if (peerId == null || !peerId.matches("[1-9][0-9]*")) return "";
        return "ZC-" + UUID.nameUUIDFromBytes(peerId.getBytes(StandardCharsets.UTF_8)) + "-";
    }

    public static void attach(Object chatView) {
        if (Build.VERSION.SDK_INT < 29) return;
        try {
            Object anchor = field(chatView, "v4");
            if (!(anchor instanceof View)) return;
            View drawer = (View) anchor;
            if (!(drawer.getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) drawer.getParent();
            View button = parent.findViewWithTag(TAG);
            Object presenter = field(chatView, "H1");
            String key = presenter == null ? "" : prefix((String) presenter.getClass().getMethod("e2").invoke(presenter));
            if (key.isEmpty() || drawer.getVisibility() != View.VISIBLE) {
                if (button != null) parent.removeView(button);
                return;
            }
            Context context = drawer.getContext();
            if (button == null) {
                button = (View) Class.forName("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton")
                    .getConstructor(Context.class, android.util.AttributeSet.class).newInstance(context, null);
                int icon = context.getResources().getIdentifier("zds_ic_mic_line_24", "drawable", context.getPackageName());
                if (icon == 0) return;
                button.getClass().getMethod("setIconDrawable", Drawable.class).invoke(button, context.getDrawable(icon));
                button.setTag(TAG);
                button.setContentDescription("Bản ghi cuộc gọi");
                parent.addView(button, parent.indexOfChild(drawer));
            }
            button.setOnClickListener(view -> {
                Activity activity = ZaloEnv.activityOf(view.getContext());
                if (activity != null && !activity.isFinishing()) open(activity, key);
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "Cannot attach recording library", failure);
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).get(owner);
    }

    private static final class Recording {
        final Uri uri;
        final String title;
        final long added;
        final long duration;
        final String direction;
        Recording(Uri uri, String title, long added, long duration) {
            this.uri = uri;
            boolean incoming = title.startsWith("@in@");
            boolean outgoing = title.startsWith("@out@");
            this.title = incoming || outgoing ? title.substring(incoming ? 4 : 5) : title;
            java.util.regex.Matcher legacy = java.util.regex.Pattern
                .compile("_(in|out)_\\d{8}_\\d{6}(?: \\(\\d+\\))?\\.(?:m4a|wav)$", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(title.replaceFirst("-legacy-\\d+(?=\\.)", ""));
            direction = incoming ? "IN" : outgoing ? "OUT" :
                legacy.find() ? legacy.group(1).toUpperCase(java.util.Locale.ROOT) : "";
            this.added = added;
            this.duration = duration;
        }
    }

    private static List<Recording> query(Context context, String key) {
        Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        List<Recording> rows = new ArrayList<>();
        try (Cursor cursor = context.getContentResolver().query(collection,
                new String[] {"_id", "_display_name", "date_added", "duration"},
                "relative_path = ? AND _display_name LIKE ? AND is_pending = 0",
                new String[] {RecordingSaver.RELATIVE_PATH + "/", key + "%"}, "date_added DESC")) {
            if (cursor != null) while (cursor.moveToNext()) {
                String name = cursor.getString(1);
                if (name != null && name.startsWith(key)) {
                    rows.add(new Recording(ContentUris.withAppendedId(collection, cursor.getLong(0)),
                        displayName(name, key), cursor.getLong(2), cursor.getLong(3)));
                }
            }
        }
        java.io.File[] privateFiles = RecordingSaver.privateDirectory(context).listFiles(
            (dir, name) -> name.startsWith(key) && (name.endsWith(".m4a") || name.endsWith(".wav")));
        if (privateFiles != null) for (java.io.File file : privateFiles) {
            long duration = -1;
            android.media.MediaMetadataRetriever info = new android.media.MediaMetadataRetriever();
            try {
                info.setDataSource(file.getAbsolutePath());
                duration = Long.parseLong(info.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION));
            } catch (RuntimeException ignored) {
                // The inline player can still report failures for unreadable recordings.
            } finally {
                try { info.release(); } catch (Exception ignored) { }
            }
            rows.add(new Recording(Uri.fromFile(file), displayName(file.getName(), key),
                file.lastModified() / 1000, duration));
        }
        rows.sort(java.util.Comparator.comparingLong((Recording row) -> row.added).reversed());
        return rows;
    }

    private static void shareRecordings(Activity activity, java.util.Collection<Recording> selected) {
        if (selected.isEmpty()) return;
        ArrayList<Uri> streams = new ArrayList<>();
        for (Recording row : selected) {
            streams.add("file".equals(row.uri.getScheme())
                ? RecordingShareProvider.uri(activity, new java.io.File(row.uri.getPath())) : row.uri);
        }
        android.content.Intent intent = new android.content.Intent(streams.size() == 1
            ? android.content.Intent.ACTION_SEND : android.content.Intent.ACTION_SEND_MULTIPLE);
        intent.setType("audio/*");
        if (streams.size() == 1) intent.putExtra(android.content.Intent.EXTRA_STREAM, streams.get(0));
        else intent.putParcelableArrayListExtra(android.content.Intent.EXTRA_STREAM, streams);
        android.content.ClipData clip = android.content.ClipData.newRawUri("Bản ghi cuộc gọi", streams.get(0));
        for (int i = 1; i < streams.size(); i++) clip.addItem(new android.content.ClipData.Item(streams.get(i)));
        intent.setClipData(clip);
        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivity(android.content.Intent.createChooser(intent, "Chia sẻ bản ghi"));
        } catch (RuntimeException failure) {
            android.widget.Toast.makeText(activity, "Không thể chia sẻ bản ghi", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private static String durationText(long millis) {
        if (millis <= 0) return "—";
        long seconds = millis / 1000;
        return String.format(java.util.Locale.ROOT, "%d phút %02d giây", seconds / 60, seconds % 60);
    }

    private static int dp(Context context, int size) {
        return Math.round(size * context.getResources().getDisplayMetrics().density);
    }

    private static String displayName(String name, String key) {
        return key.isEmpty() ? name.replaceFirst("^ZC-[0-9a-fA-F-]{36}-", "") : name.substring(key.length());
    }

    public static void openAll(Activity activity) {
        if (Build.VERSION.SDK_INT >= 29 && !activity.isFinishing()) open(activity, "");
    }

    private static void open(Activity activity, String key) {
        RecordingRetention.check(activity);
        IO.execute(() -> {
            try {
                List<Recording> rows = query(activity, key);
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) show(activity, key, rows);
                });
            } catch (RuntimeException failure) {
                NezumiLog.w(Patch.CALL_RECORDING, TAG, "Cannot read recordings", failure);
                activity.runOnUiThread(() -> Toast.makeText(activity, "Không đọc được bản ghi",
                    Toast.LENGTH_SHORT).show());
            }
        });
    }

    private static void styleSelectionBox(android.widget.CompoundButton box, int rim, boolean checked) {
        box.setButtonDrawable(null);
        box.setBackground(selectionBox(box.getContext(), rim, checked));
        box.setGravity(android.view.Gravity.CENTER);
        box.setPadding(0, 0, 0, 0);
        box.setIncludeFontPadding(false);
        box.setTextSize(15);
        box.setTextColor(0xFFFFFFFF);
        box.setText("");
        box.setForeground(checked ? centeredCheck(box.getContext()) : null);
    }

    private static android.graphics.drawable.Drawable centeredCheck(Context context) {
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint paint = new android.graphics.Paint(3);
            private final android.graphics.Path path = new android.graphics.Path();

            @Override public void draw(android.graphics.Canvas canvas) {
                float x = getBounds().exactCenterX(), y = getBounds().exactCenterY();
                paint.setColor(0xFFFFFFFF);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(context, 2));
                paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                path.reset();
                path.moveTo(x - dp(context, 5), y);
                path.lineTo(x - dp(context, 2), y + dp(context, 3));
                path.lineTo(x + dp(context, 5), y - dp(context, 4));
                canvas.drawPath(path, paint);
            }

            @Override public void setAlpha(int alpha) { }
            @Override public void setColorFilter(android.graphics.ColorFilter filter) { }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static android.graphics.drawable.Drawable selectionBox(Context context, int rim, boolean checked) {
        android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
        circle.setCornerRadius(dp(context, 6));
        circle.setColor(checked ? 0xFF2879EA : 0x00000000);
        circle.setStroke(dp(context, 1), checked ? 0xFF2879EA : rim);
        return new android.graphics.drawable.InsetDrawable(circle, dp(context, 14));
    }

    private static android.graphics.drawable.Drawable roundButton(Context context, int fill, int stroke) {
        android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
        circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        circle.setColor(fill);
        circle.setStroke(dp(context, 1), stroke);
        android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x5584BAFF), circle, null);
        return new android.graphics.drawable.InsetDrawable(ripple, dp(context, 8));
    }

    private static void show(Activity activity, String key, List<Recording> rows) {
        try {
            boolean dark = (activity.getResources().getConfiguration().uiMode & 0x30) == 0x20;
            int text = dark ? 0xFFE8EFFA : 0xFF14243C;
            int muted = dark ? 0xFFAABAD1 : 0xFF526782;
            int cardColor = dark ? 0xFF273448 : 0xFFF1F6FE;
            android.app.Dialog page = new android.app.Dialog(activity);
            InlinePlayback playback = new InlinePlayback(activity);
            page.setOnDismissListener(dialog -> playback.close());
            page.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            LinearLayout panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
            surface.setColor(dark ? 0xFF20262E : 0xFFFFFFFF);
            surface.setCornerRadius(dp(activity, 12));
            panel.setBackground(surface);
            panel.setClipToOutline(true);
            LinearLayout header = new LinearLayout(activity);
            header.setGravity(android.view.Gravity.CENTER_VERTICAL);
            header.setBackgroundColor(dark ? 0xFF173C65 : 0xFF0063D3);
            ImageButton back = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle) {
                private final android.graphics.Paint arrow = new android.graphics.Paint(3);
                private final android.graphics.Path chevron = new android.graphics.Path();

                @Override protected void onDraw(android.graphics.Canvas canvas) {
                    super.onDraw(canvas);
                    float x = getWidth() / 2f, y = getHeight() / 2f;
                    float dx = dp(getContext(), 4), dy = dp(getContext(), 7);
                    x += dx * 0.25f;
                    arrow.setColor(0xFFFFFFFF);
                    arrow.setStyle(android.graphics.Paint.Style.STROKE);
                    arrow.setStrokeWidth(dp(getContext(), 2));
                    arrow.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                    arrow.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                    chevron.reset();
                    chevron.moveTo(x + dx, y - dy);
                    chevron.lineTo(x - dx, y);
                    chevron.lineTo(x + dx, y + dy);
                    canvas.drawPath(chevron, arrow);
                }
            };
            back.setBackground(roundButton(activity, 0x22FFFFFF, 0x99FFFFFF));
            back.setContentDescription("Đóng bản ghi");
            header.addView(back, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
            TextView title = new TextView(activity);
            title.setText("Danh sách ghi âm");
            title.setTextColor(0xFFFFFFFF);
            title.setTextSize(16);
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            ImageButton share = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            share.setImageResource(android.R.drawable.ic_menu_share);
            share.setColorFilter(0xFFFFFFFF);
            share.setContentDescription("Chia sẻ toàn bộ bản ghi");
            share.setEnabled(!rows.isEmpty());
            share.setOnClickListener(view -> shareRecordings(activity, rows));
            header.setPadding(0, 0, dp(activity, 16), 0);
            header.addView(share, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
            panel.addView(header);

            TextView count = new TextView(activity);
            long total = 0;
            int unknown = 0;
            for (Recording row : rows) {
                if (row.duration > 0) total += row.duration;
                else unknown++;
            }
            String totalLabel = rows.isEmpty() ? "0:00" : unknown == rows.size() ? "Chưa rõ tổng thời lượng"
                : (unknown == 0 ? "" : "Đã xác định: ") + durationText(total);
            count.setText(rows.size() + " bản ghi · " + totalLabel
                + (unknown == 0 ? "" : " · " + unknown + " chưa rõ thời lượng"));
            count.setTextColor(muted);
            count.setPadding(dp(activity, 22), dp(activity, 8), dp(activity, 16), dp(activity, 12));
            LinearLayout summary = new LinearLayout(activity);
            summary.setGravity(android.view.Gravity.CENTER_VERTICAL);
            summary.setMinimumHeight(dp(activity, 48));
            summary.addView(count, new LinearLayout.LayoutParams(0, -2, 1));
            panel.addView(summary);
            android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
            LinearLayout list = new LinearLayout(activity);
            list.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(list);
            panel.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
            int red = dark ? 0xFFFFA8AD : 0xFFAA2532;
            LinearLayout actions = new LinearLayout(activity);
            actions.setGravity(android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
            actions.setPadding(0, 0, dp(activity, 16), 0);
            CheckBox selectAll = new CheckBox(activity);
            styleSelectionBox(selectAll, muted, false);
            selectAll.setContentDescription("Chọn tất cả");
            ImageButton trash = new ImageButton(activity, null, android.R.attr.borderlessButtonStyle);
            int trashIcon = activity.getResources().getIdentifier("zds_ic_delete_line_24", "drawable",
                activity.getPackageName());
            trash.setImageResource(trashIcon != 0 ? trashIcon : android.R.drawable.ic_menu_delete);
            trash.setColorFilter(red);
            trash.setContentDescription("Xóa bản ghi đã chọn");
            trash.setVisibility(View.GONE);
            actions.addView(trash, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
            actions.setVisibility(View.GONE);
            LinearLayout.LayoutParams selectAllPlacement = new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48));
            selectAllPlacement.setMarginStart(dp(activity, 22));
            selectAll.setVisibility(View.GONE);
            summary.addView(selectAll, 0, selectAllPlacement);
            summary.addView(actions);

            List<CheckBox> choices = new ArrayList<>();
            List<Button> playButtons = new ArrayList<>();
            java.util.Set<Recording> selected = new java.util.LinkedHashSet<>();
            for (int index = 0; index < rows.size(); index++) {
                Recording row = rows.get(index);
                LinearLayout card = new LinearLayout(activity);
                card.setGravity(android.view.Gravity.CENTER_VERTICAL);
                card.setPadding(dp(activity, 10), dp(activity, 7), dp(activity, 4), dp(activity, 7));
                android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
                background.setColor(cardColor);
                background.setCornerRadius(dp(activity, 12));
                card.setBackground(background);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
                cardParams.setMargins(dp(activity, 12), 0, dp(activity, 12), dp(activity, 8));
                list.addView(card, cardParams);

                LinearLayout details = new LinearLayout(activity);
                details.setOrientation(LinearLayout.VERTICAL);
                String date = android.text.format.DateFormat.format("dd/MM/yyyy · HH:mm", row.added * 1000).toString();
                TextView dateView = new TextView(activity);
                dateView.setText(date);
                dateView.setTextColor(text);
                dateView.setTextSize(14);
                boolean incoming = "IN".equals(row.direction);
                boolean knownDirection = !row.direction.isEmpty();
                int directionColor = incoming ? (dark ? 0xFFFF8791 : 0xFFB91F39)
                    : knownDirection ? (dark ? 0xFF91C9FF : 0xFF155BC4) : muted;
                LinearLayout dateLine = new LinearLayout(activity);
                dateLine.setGravity(android.view.Gravity.CENTER_VERTICAL);
                dateLine.addView(dateView);
                if (knownDirection) {
                    TextView badge = new TextView(activity);
                    badge.setText(row.direction);
                    badge.setContentDescription(incoming ? "Cuộc gọi đến" : "Cuộc gọi đi");
                    badge.setTextColor(directionColor);
                    badge.setTextSize(11);
                    badge.setTypeface(null, android.graphics.Typeface.BOLD);
                    badge.setPadding(dp(activity, 5), dp(activity, 2), dp(activity, 5), dp(activity, 2));
                    android.graphics.drawable.GradientDrawable badgeBackground =
                        new android.graphics.drawable.GradientDrawable();
                    badgeBackground.setCornerRadius(dp(activity, 5));
                    badgeBackground.setColor(incoming ? (dark ? 0xFF49272F : 0xFFFCE3E8)
                        : (dark ? 0xFF223C5A : 0xFFE0EDFF));
                    badge.setBackground(badgeBackground);
                    LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(-2, -2);
                    badgeParams.setMarginStart(dp(activity, 6));
                    dateLine.addView(badge, badgeParams);
                }
                details.addView(dateLine);
                TextView duration = new TextView(activity);
                duration.setText(durationText(row.duration));
                duration.setTextColor(directionColor);
                duration.setTypeface(null, android.graphics.Typeface.BOLD);
                duration.setTextSize(13);
                LinearLayout subline = new LinearLayout(activity);
                subline.setGravity(android.view.Gravity.CENTER_VERTICAL);
                subline.addView(duration);
                Wave wave = new Wave(activity, directionColor);
                wave.setVisibility(View.INVISIBLE);
                android.widget.FrameLayout scrubber = new android.widget.FrameLayout(activity);
                scrubber.addView(wave, new android.widget.FrameLayout.LayoutParams(-1, dp(activity, 16),
                    android.view.Gravity.CENTER_VERTICAL));
                android.widget.SeekBar seek = new android.widget.SeekBar(activity);
                seek.setVisibility(View.INVISIBLE);
                seek.setContentDescription("Tua bản ghi " + date);
                seek.setProgressDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                seek.setSplitTrack(false);
                int thumbSize = dp(activity, 12);
                android.graphics.drawable.GradientDrawable thumb = new android.graphics.drawable.GradientDrawable();
                thumb.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                thumb.setSize(thumbSize, thumbSize);
                thumb.setColor(directionColor);
                seek.setThumb(thumb);
                seek.setThumbOffset(thumbSize / 2);
                seek.setPaddingRelative(thumbSize / 2, 0, thumbSize / 2, 0);
                scrubber.addView(seek, new android.widget.FrameLayout.LayoutParams(-1, -1));
                LinearLayout.LayoutParams waveParams = new LinearLayout.LayoutParams(0, dp(activity, 24), 1);
                waveParams.setMarginStart(dp(activity, 9));
                subline.addView(scrubber, waveParams);
                details.addView(subline);
                card.addView(details, new LinearLayout.LayoutParams(0, -2, 1));

                Button playButton = new Button(activity, null, android.R.attr.borderlessButtonStyle);
                playButton.setText("▶");
                playButton.setTextColor(text);
                playButton.setBackground(roundButton(activity, dark ? 0x33458DDC : 0x222758A2,
                    dark ? 0x807DB4F1 : 0x807494B8));
                playButtons.add(playButton);
                playButton.setContentDescription("Nghe bản ghi " + date);

                card.addView(playButton, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
                CheckBox choice = new CheckBox(activity);
                styleSelectionBox(choice, muted, false);
                choice.setContentDescription("Chọn bản ghi " + (index + 1));
                choices.add(choice);
                choice.setVisibility(View.GONE);
                choice.setOnCheckedChangeListener((button, checked) -> {
                    if (checked) selected.add(row);
                    else selected.remove(row);
                    styleSelectionBox(button, muted, checked);
                    trash.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);

                    selectAll.setContentDescription(selected.size() == rows.size() ? "Bỏ chọn tất cả" : "Chọn tất cả");
                    selectAll.setChecked(selected.size() == rows.size());
                    styleSelectionBox(selectAll, muted, selectAll.isChecked());
                });
                card.addView(choice, 0, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
                View.OnLongClickListener enterSelection = view -> {
                    playback.close();
                    actions.setVisibility(View.VISIBLE);
                    selectAll.setVisibility(View.VISIBLE);
                    count.setPadding(0, count.getPaddingTop(), count.getPaddingRight(), count.getPaddingBottom());
                    for (CheckBox item : choices) item.setVisibility(View.VISIBLE);
                    for (Button item : playButtons) item.setVisibility(View.GONE);
                    choice.setChecked(true);
                    return true;
                };
                card.setOnLongClickListener(enterSelection);
                details.setOnLongClickListener(enterSelection);
                playButton.setOnLongClickListener(enterSelection);
                View.OnClickListener onRowClick = view -> {
                    if (actions.getVisibility() == View.VISIBLE) choice.toggle();
                    else playback.toggle(row, wave, seek, playButton, date);
                };
                card.setOnClickListener(onRowClick);
                details.setOnClickListener(onRowClick);
                playButton.setOnClickListener(onRowClick);
            }
            selectAll.setOnClickListener(view -> {
                boolean check = selectAll.isChecked();
                for (CheckBox choice : choices) choice.setChecked(check);
            });
            Runnable exitSelection = () -> {
                for (CheckBox choice : choices) {
                    choice.setChecked(false);
                    choice.setVisibility(View.GONE);
                }
                actions.setVisibility(View.GONE);
                count.setPadding(dp(activity, 22), count.getPaddingTop(), count.getPaddingRight(), count.getPaddingBottom());
                for (Button item : playButtons) item.setVisibility(View.VISIBLE);
            };

            back.setOnClickListener(view -> {
                if (actions.getVisibility() == View.VISIBLE) exitSelection.run();
                else page.dismiss();
            });
            page.setOnKeyListener((dialog, keyCode, event) -> {
                if (keyCode != android.view.KeyEvent.KEYCODE_BACK || actions.getVisibility() != View.VISIBLE) return false;
                if (event.getAction() == android.view.KeyEvent.ACTION_UP && !event.isCanceled()) exitSelection.run();
                return true;
            });

            trash.setOnClickListener(view -> {
                if (!selected.isEmpty()) confirmDelete(activity, key, new ArrayList<>(selected), page);
            });
            page.setContentView(panel);
            android.view.Window window = page.getWindow();
            window.setBackgroundDrawableResource(android.R.color.transparent);
            page.show();
            android.content.res.Configuration config = activity.getResources().getConfiguration();
            window.setLayout(dp(activity, Math.min(380, Math.max(1, config.screenWidthDp - 24))),
                dp(activity, Math.min(340, Math.max(1, config.screenHeightDp - 32))));
        } catch (RuntimeException failure) {
            Toast.makeText(activity, "Không mở được bản ghi cuộc gọi", Toast.LENGTH_SHORT).show();
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "Cannot list recordings", failure);
        }
    }
    private static final class InlinePlayback {
        private final Activity activity;
        private MediaPlayer player;
        private android.media.audiofx.Visualizer visualizer;
        private Wave wave;
        private android.widget.SeekBar seek;
        private Button button;
        private String date;
        private boolean prepared;
        private boolean dragging;
        private boolean waitingForSeek;
        private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        private final Runnable tick = new Runnable() {
            @Override public void run() {
                if (!prepared || player == null) return;
                try {
                    if (!dragging && !waitingForSeek) seek.setProgress(player.getCurrentPosition());
                    if (player.isPlaying()) handler.postDelayed(this, 50);
                } catch (RuntimeException failure) { failed(); }
            }
        };

        InlinePlayback(Activity activity) { this.activity = activity; }

        void toggle(Recording recording, Wave target, android.widget.SeekBar slider, Button control, String label) {
            if (wave == target) {
                if (!prepared) return;
                try {
                    if (player.isPlaying()) player.pause();
                    else player.start();
                    updateButton(player.isPlaying());
                    refreshProgress();
                } catch (RuntimeException failure) { failed(); }
                return;
            }
            close();
            wave = target;
            seek = slider;
            button = control;
            date = label;
            try {
                player = new MediaPlayer();
                if ("file".equals(recording.uri.getScheme())) player.setDataSource(recording.uri.getPath());
                else player.setDataSource(activity, recording.uri);
                player.setOnPreparedListener(ready -> {
                    if (ready != player) return;
                    prepared = true;
                    try {
                        attachWave(ready.getAudioSessionId());
                        ready.start();
                        wave.setVisibility(View.VISIBLE);
                        bindSeek(ready.getDuration());
                        updateButton(true);
                        refreshProgress();
                    } catch (RuntimeException failure) { failed(); }
                });
                player.setOnCompletionListener(done -> { if (done == player) close(); });
                player.setOnSeekCompleteListener(done -> {
                    if (done == player) {
                        waitingForSeek = false;
                        refreshProgress();
                    }
                });
                player.setOnErrorListener((failedPlayer, what, extra) -> {
                    if (failedPlayer == player) failed();
                    return true;
                });
                player.prepareAsync();
            } catch (IOException | RuntimeException failure) { failed(); }
        }

        private void bindSeek(int duration) {
            if (duration <= 0) return;
            seek.setMax(duration);
            seek.setProgress(0);
            seek.setKeyProgressIncrement(Math.min(duration, 5000));
            seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override public void onStartTrackingTouch(android.widget.SeekBar bar) { dragging = true; }
                @Override public void onStopTrackingTouch(android.widget.SeekBar bar) {
                    dragging = false;
                    seekTo(bar.getProgress());
                }
                @Override public void onProgressChanged(android.widget.SeekBar bar, int value, boolean fromUser) {
                    if (fromUser && !dragging) seekTo(value);
                }
            });
            seek.setVisibility(View.VISIBLE);
        }

        private void seekTo(int milliseconds) {
            if (!prepared) return;
            try {
                waitingForSeek = true;
                player.seekTo(milliseconds, MediaPlayer.SEEK_CLOSEST);
            } catch (RuntimeException failure) { failed(); }
        }

        private void refreshProgress() {
            handler.removeCallbacks(tick);
            handler.post(tick);
        }

        private void attachWave(int session) {
            if (session <= 0) return;
            try {
                visualizer = new android.media.audiofx.Visualizer(session);
                visualizer.setDataCaptureListener(new android.media.audiofx.Visualizer.OnDataCaptureListener() {
                    @Override public void onWaveFormDataCapture(android.media.audiofx.Visualizer effect, byte[] samples, int rate) {
                        if (effect == visualizer && wave != null && player.isPlaying()) wave.update(samples);
                    }
                    @Override public void onFftDataCapture(android.media.audiofx.Visualizer effect, byte[] fft, int rate) {}
                }, Math.min(20000, android.media.audiofx.Visualizer.getMaxCaptureRate()), true, false);
                visualizer.setEnabled(true);
            } catch (RuntimeException unavailable) {
                if (visualizer != null) visualizer.release();
                visualizer = null;
            }
        }

        private void updateButton(boolean playing) {
            button.setText(playing ? "Ⅱ" : "▶");
            button.setContentDescription((playing ? "Tạm dừng bản ghi " : "Nghe bản ghi ") + date);
        }

        private void failed() {
            close();
            Toast.makeText(activity, "Không phát được bản ghi", Toast.LENGTH_SHORT).show();
        }

        void close() {
            handler.removeCallbacks(tick);
            dragging = false;
            waitingForSeek = false;
            if (visualizer != null) {
                visualizer.release();
                visualizer = null;
            }
            if (player != null) {
                player.release();
                player = null;
            }
            prepared = false;
            if (wave != null) {
                wave.setVisibility(View.INVISIBLE);
                wave.clear();
                seek.setVisibility(View.INVISIBLE);
                seek.setOnSeekBarChangeListener(null);
                seek = null;
                updateButton(false);
                wave = null;
                button = null;
            }
        }
    }

    private static final class Wave extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final float[] peaks = new float[16];

        Wave(Context context, int color) {
            super(context);
            paint.setColor(color);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(dp(context, 2));
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void update(byte[] samples) {
            for (int index = 0; index < peaks.length; index++) {
                int peak = 0;
                for (int i = index * samples.length / peaks.length; i < (index + 1) * samples.length / peaks.length; i++) {
                    peak = Math.max(peak, Math.abs((samples[i] & 255) - 128));
                }
                peaks[index] += (peak / 128f - peaks[index]) * 0.35f;
            }
            invalidate();
        }

        void clear() {
            java.util.Arrays.fill(peaks, 0f);
            invalidate();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            float center = getHeight() / 2f;
            float width = getWidth() / (float) peaks.length;
            path.rewind();
            path.moveTo(0, center);
            for (int index = 0; index < peaks.length; index++) {
                float x = index * width;
                float crest = center + (index % 2 == 0 ? -1 : 1) * center * peaks[index];
                path.cubicTo(x + width * .28f, crest, x + width * .72f, crest, x + width, center);
            }
            canvas.drawPath(path, paint);
        }
    }

    private static void confirmDelete(Activity activity, String key, List<Recording> rows, android.app.Dialog source) {
        new AlertDialog.Builder(activity)
            .setTitle(rows.size() == 1 ? "Xóa bản ghi này?" : "Xóa các bản ghi đã chọn?")
            .setMessage("Sẽ xóa " + rows.size() + " tệp ghi âm.")
            .setNegativeButton("Hủy", (dialog, which) -> { if (source == null) open(activity, key); })
            .setPositiveButton("Xóa", (dialog, which) -> {
                if (source != null) source.dismiss();
                int failed = 0;
                for (Recording row : rows) {
                    try {
                        if ("file".equals(row.uri.getScheme())) {
                            if (!new java.io.File(row.uri.getPath()).delete()) failed++;
                            continue;
                        }
                        if (activity.getContentResolver().delete(row.uri,
                                "relative_path = ? AND _display_name LIKE ?",
                                new String[] {RecordingSaver.RELATIVE_PATH + "/", key + "%"}) != 1) failed++;
                    } catch (RuntimeException failure) {
                        failed++;
                    }
                }
                if (failed > 0) Toast.makeText(activity, "Không xóa được " + failed + " bản ghi",
                    Toast.LENGTH_SHORT).show();
                open(activity, key);
            }).show();
    }
}
