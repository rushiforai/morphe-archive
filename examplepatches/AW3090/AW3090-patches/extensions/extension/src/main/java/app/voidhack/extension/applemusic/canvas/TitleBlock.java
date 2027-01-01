package app.voidhack.extension.applemusic.canvas;

import android.app.Activity;
import android.content.Context;
import android.view.Gravity;
import android.util.TypedValue;
import android.text.SpannableStringBuilder;
import android.text.Layout;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;
import android.widget.ImageView;
import android.view.ViewOutlineProvider;
import android.media.MediaMetadata;
import android.graphics.drawable.Drawable;
import android.graphics.Outline;
import android.graphics.Bitmap;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Vị trí của tên bài, nghệ sĩ và dòng lời bên dưới. */
final class TitleBlock {
    /** Khoảng cách từ tên nghệ sĩ xuống dòng lời; tăng để hạ lời, giảm để xa thanh thời lượng. */
    private static final float LYRIC_GAP_DP = 10f;
    private final Map<ViewGroup, Boolean> unclipped = new LinkedHashMap<>();
    private LyricView lyric;
    private float lyricShift;
    private View title, subtitle;
    private float offset;
    /** Ảnh bìa nhỏ cạnh tên bài khi player ẩn; art chạy 0..1 theo hiệu ứng hiện/thu. */
    private ImageView thumb;
    private float art;
    private Object thumbSource;
    private long thumbCheckedAt;
    private static final float THUMB_GAP_DP = 12f, THUMB_ANIM_MS = 260f;
    private final List<View> buttons = new ArrayList<>();
    private long nextSearch;
    private long lastFrame, lineAt;
    private int shownLine = Integer.MIN_VALUE;
    private float lyricTop;
    private int lyricSung = -1;
    private static final float LINE_ANIM_MS = 280f;

    /** Tên bài đang bị dời khỏi chỗ mặc định (player đang ẩn hoặc đang chừa chỗ cho lời). */
    boolean displaced() {
        return offset != 0f || art != 0f;
    }

    /** Tên bài còn thấp hơn chỗ của nó đủ nhiều để nút hiện ra sẽ đè lên. */
    boolean covering(float density) {
        return offset > 8f * density;
    }

    void update(Activity a, ViewGroup root) {
        View container = find(a, root, "player_container");
        if (container == null) return;
        View newTitle = find(a, container, "title"), newSubtitle = find(a, container, "subtitle");
        if (newTitle != title || newSubtitle != subtitle) {
            reset();
            title = newTitle;
            subtitle = newSubtitle;
        }
        if (title == null || subtitle == null) return;
        float d = a.getResources().getDisplayMetrics().density;
        View artwork = find(a, root, "artwork_container");
        boolean open = artwork != null && artwork.isShown();
        List<Lyrics.Line> lines = Lyrics.current;
        // Chỉ hiện dòng lời khi Canvas đang chạy và player đã ẩn; Now Playing mặc định giữ nguyên.
        boolean hidden = PlayerGestures.stage != null && PlayerGestures.stage.isHidden();
        boolean withLyric = open && hidden && !lines.isEmpty()
            && CanvasSettings.preferences(a).getBoolean("lyric_line", true);

        if (lyric == null || lyric.getParent() != root) {
            if (lyric != null && lyric.getParent() != null) ((ViewGroup) lyric.getParent()).removeView(lyric);
            lyric = new LyricView(a);
            lyric.setTextSize(17);
            lyric.setTypeface(Typeface.DEFAULT_BOLD);
            // Nghiêng bằng nét vẽ nên áp dụng được cả với font không có bản nghiêng.
            lyric.getPaint().setTextSkewX(-0.22f);
            shownLyric = new WeakReference<>(lyric);
            lyric.setMaxLines(1);
            lyric.setHorizontallyScrolling(true);
            lyric.setIncludeFontPadding(false);
            lyric.setShadowLayer(4 * d, 0, d, 0x66000000);
            lyric.setVisibility(View.INVISIBLE);
            root.addView(lyric, new ViewGroup.LayoutParams(-2, -2));
        }

        int[] at = new int[2], base = new int[2];
        subtitle.getLocationOnScreen(at);
        root.getLocationOnScreen(base);
        float naturalBottom = at[1] - base[1] - subtitle.getTranslationY() + subtitle.getHeight();
        // Vị trí gốc, không tính phần đang bị ảnh nhỏ đẩy sang phải.
        float natural = at[0] - base[0] - subtitle.getTranslationX();
        int left = Math.round(natural);
        // Ở màn hình ngang tên bài nằm ở cột phải, nên không thể lấy lề trái làm lề phải.
        int margin = left > root.getWidth() / 4 ? Math.round(24 * d) : left;
        int width = Math.max(0, root.getWidth() - left - margin);
        // The lyric sits below the thumbnail, so it may run almost to the right edge.
        int lyricWidth = Math.max(0, root.getWidth() - left - margin / 2);
        if (withLyric) {
            matchTitleFont();
        }
        // Ảnh nhỏ cao bằng khối tên bài và nghệ sĩ.
        int[] titleAt = new int[2];
        title.getLocationOnScreen(titleAt);
        float blockTop = titleAt[1] - base[1] - title.getTranslationY();
        int size = Math.max(0, Math.round(naturalBottom - blockTop));
        float push = size + THUMB_GAP_DP * d;
        boolean withArt = open && hidden && size > 0 && refreshThumb(a, root);
        if (withArt) width = Math.max(0, width - Math.round(push));
        // Player ẩn thì cụm nút cũng mờ đi: cho tên bài và nghệ sĩ dùng hết bề ngang.
        boolean roomy = open && hidden;
        // Tên vừa bề ngang thì nới chính dòng gốc; tên dài hơn thì dùng bản chữ riêng để trôi, vì
        // dòng gốc bị app thu lại liên tục nên hiệu ứng chạy chữ cứ khởi động lại.
        boolean longTitle = roomy && !fits(title, width), longSubtitle = roomy && !fits(subtitle, width);
        widen(title, roomy && !longTitle, width);
        widen(subtitle, roomy && !longSubtitle, width);
        float lyricSpace = withLyric ? lyric.getLineHeight() + 8 * d : 0f;
        float target = 0f;
        if (open && hidden) target = Math.max(0f, root.getHeight() - 48 * d - lyricSpace - naturalBottom);
        else if (withLyric) target = -lyricSpace;

        long now = SystemClock.uptimeMillis();
        // Player đang hiện thì tên bài về chỗ nhanh hơn, để nút không phải chờ lâu.
        float frame = Math.min(now - lastFrame, 32);
        float step = Math.min(1f, frame / (hidden ? 110f : 75f));
        lastFrame = now;
        if (Math.abs(target - offset) > 0.5f) {
            offset += (target - offset) * step;
            root.postInvalidateOnAnimation();
        } else offset = target;
        if (offset != 0f) unclip(root);
        // Ảnh chỉ hiện sau khi tên bài đã gần xuống tới chỗ; player hiện lại thì thu ngay.
        float goal = withArt && Math.abs(target - offset) < 40 * d ? 1f : 0f;
        float move = Math.max(8f, Math.min(32f, frame)) / THUMB_ANIM_MS;
        if (art != goal) {
            art = goal > art ? Math.min(goal, art + move) : Math.max(goal, art - move);
            root.postInvalidateOnAnimation();
        }
        float shown = 1f - (1f - art) * (1f - art) * (1f - art);
        title.setTranslationY(offset);
        subtitle.setTranslationY(offset);
        title.setTranslationX(push * shown);
        subtitle.setTranslationX(push * shown);
        placeThumb(root, natural, blockTop + offset, size, shown);
        moveButtons(a, (ViewGroup) container, root, naturalBottom, d);
        // Gọi sau khi đã đặt vị trí mới để bản chữ riêng đi cùng khung hình.
        titleRun.update(title, root, longTitle && !swiping, width);
        subtitleRun.update(subtitle, root, longSubtitle && !swiping, width);
        if (offset == 0f) clipAgain();
        managePreview(a);

        if (!withLyric) {
            // Player hiện lại thì dòng lời mờ đi thay vì biến mất đột ngột.
            if (lyric.getVisibility() == View.VISIBLE && lyric.getAlpha() > 0.02f) {
                lyric.setAlpha(Math.max(0f, lyric.getAlpha() - step * 1.5f));
                lyric.setTranslationY(lyricTop);
                root.postInvalidateOnAnimation();
            } else {
                lyric.setVisibility(View.INVISIBLE);
            }
            return;
        }
        float x = natural;
        lyric.setVisibility(View.VISIBLE);
        if (lyric.getMaxWidth() != lyricWidth) {
            lyric.setMaxWidth(lyricWidth);
            lyric.setMinWidth(lyricWidth);
        }
        lyric.setTranslationX(x - lyric.getLeft());
        lyricTop = naturalBottom + offset + LYRIC_GAP_DP * d - lyric.getTop();
        show(lines);
        // Dòng mới trượt nhẹ từ dưới lên và rõ dần.
        float t = Math.min(1f, (now - lineAt) / LINE_ANIM_MS);
        float eased = 1f - (1f - t) * (1f - t);
        lyric.setTranslationY(lyricTop + (1f - eased) * 10 * d);
        lyric.setAlpha(eased);
        if (t < 1f) root.postInvalidateOnAnimation();
        root.postInvalidateDelayed(80);
    }

    // Lấy ảnh bìa của bài đang phát; false nếu chưa có ảnh nào.
    private boolean refreshThumb(Activity a, ViewGroup root) {
        // Đọc metadata kèm ảnh tốn kém, mà hàm này chạy ở mỗi khung hình: nửa giây hỏi một lần là đủ.
        long now = SystemClock.uptimeMillis();
        if (thumb != null && thumb.getParent() == root && thumbSource != null && now - thumbCheckedAt < 500)
            return true;
        thumbCheckedAt = now;
        MediaSession session = PlayerGestures.session.get();
        MediaMetadata song = session == null ? null : session.getController().getMetadata();
        Bitmap bitmap = song == null ? null : song.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (bitmap == null && song != null) bitmap = song.getBitmap(MediaMetadata.METADATA_KEY_ART);
        Drawable drawable = null;
        if (bitmap == null) {
            View cover = find(a, root, "artwork_image");
            if (cover instanceof ImageView) drawable = ((ImageView) cover).getDrawable();
        }
        Object source = bitmap != null ? bitmap : drawable;
        if (source == null) return false;
        if (thumb == null || thumb.getParent() != root) {
            removeThumb();
            float radius = 4 * a.getResources().getDisplayMetrics().density;
            thumb = new ImageView(a);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            thumb.setClipToOutline(true);
            thumb.setVisibility(View.INVISIBLE);
            root.addView(thumb, new ViewGroup.LayoutParams(1, 1));
            thumbSource = null;
        }
        if (source != thumbSource) {
            thumbSource = source;
            if (bitmap != null) thumb.setImageBitmap(bitmap);
            // Bản riêng: dùng chung drawable sẽ làm lệch khung ảnh bìa lớn.
            else if (drawable.getConstantState() != null)
                thumb.setImageDrawable(drawable.getConstantState().newDrawable());
            else return false;
        }
        return true;
    }

    private void placeThumb(ViewGroup root, float x, float y, int size, float shown) {
        if (thumb == null) return;
        if (shown <= 0f || size <= 0) {
            thumb.setVisibility(View.INVISIBLE);
            return;
        }
        if (thumb.getWidth() != size || thumb.getHeight() != size) {
            thumb.getLayoutParams().width = thumb.getLayoutParams().height = size;
            int exact = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY);
            thumb.measure(exact, exact);
            thumb.layout(0, 0, size, size);
        }
        thumb.setTranslationX(x - thumb.getLeft());
        thumb.setTranslationY(y - thumb.getTop());
        thumb.setScaleX(0.6f + 0.4f * shown);
        thumb.setScaleY(0.6f + 0.4f * shown);
        thumb.setAlpha(shown);
        thumb.setVisibility(View.VISIBLE);
    }

    private void removeThumb() {
        if (thumb != null && thumb.getParent() instanceof ViewGroup) ((ViewGroup) thumb.getParent()).removeView(thumb);
        thumb = null;
        thumbSource = null;
    }

    private static boolean fits(View view, int width) {
        TextView text = textIn(view);
        return text != null && text.getPaint().measureText(text.getText().toString())
                + text.getCompoundPaddingLeft() + text.getCompoundPaddingRight() <= width;
    }

    private final Run titleRun = new Run(), subtitleRun = new Run();

    /** Đang có hiệu ứng vuốt: nó tự vẽ chữ nên bản chữ trôi phải nhường. */
    boolean swiping;

    void stopRuns() {
        titleRun.stop();
        subtitleRun.stop();
    }

    /**
     * Thay chỗ dòng gốc bằng một TextView rộng hơn, tự cuộn ngay từ lúc hiện (marquee của Android
     * luôn đợi hơn 1 giây). Dòng gốc chỉ bị làm trong suốt, và chỉ khi bản thay thế đã sẵn sàng.
     */
    private static final class Run {
        private static final float DP_PER_SECOND = 30f;
        private static final String GAP = "            ";
        private TextView copy;
        private View hiding;
        private String shown;
        private float stride;
        private long started;

        void update(View view, ViewGroup root, boolean wanted, int width) {
            TextView source = textIn(view);
            // setTransitionAlpha cần Android 10; không đụng tới alpha của dòng gốc.
            if (!wanted || source == null || !view.isShown() || source.getHeight() == 0
                    || Build.VERSION.SDK_INT < 29) {
                stop();
                return;
            }
            float density = source.getResources().getDisplayMetrics().density;
            if (copy == null || copy.getParent() != root || hiding != view) {
                stop();
                copy = new TextView(source.getContext());
                copy.setSingleLine(true);
                copy.setHorizontallyScrolling(true);
                copy.setHorizontalFadingEdgeEnabled(true);
                copy.setFadingEdgeLength(Math.round(20 * density));
                copy.setIncludeFontPadding(source.getIncludeFontPadding());
                copy.setPadding(source.getPaddingLeft(), source.getPaddingTop(),
                        source.getPaddingRight(), source.getPaddingBottom());
                copy.setGravity((source.getGravity() & Gravity.VERTICAL_GRAVITY_MASK) | Gravity.LEFT);
                root.addView(copy, new ViewGroup.LayoutParams(width, source.getHeight()));
                hiding = view;
                shown = null;
            }
            String text = source.getText().toString();
            boolean changed = !text.equals(shown);
            if (changed) {
                shown = text;
                started = SystemClock.uptimeMillis();
                copy.setTextSize(TypedValue.COMPLEX_UNIT_PX, source.getTextSize());
                copy.setTypeface(source.getTypeface());
                copy.setLetterSpacing(source.getLetterSpacing());
                copy.getPaint().setFakeBoldText(source.getPaint().isFakeBoldText());
                // Hai bản nối nhau để chữ trôi vòng không có khoảng trống dài.
                SpannableStringBuilder loop = new SpannableStringBuilder(source.getText()).append(GAP);
                stride = Layout.getDesiredWidth(loop, copy.getPaint());
                copy.setText(loop.append(source.getText()));
            }
            if (copy.getCurrentTextColor() != source.getCurrentTextColor())
                copy.setTextColor(source.getCurrentTextColor());
            // Đặt khung ngay để vẽ được từ khung hình đầu tiên, không chờ lượt bố cục sau.
            if (changed || copy.getWidth() != width || copy.getHeight() != source.getHeight()) {
                copy.getLayoutParams().width = width;
                copy.getLayoutParams().height = source.getHeight();
                copy.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(source.getHeight(), View.MeasureSpec.EXACTLY));
                copy.layout(copy.getLeft(), copy.getTop(), copy.getLeft() + width,
                        copy.getTop() + source.getHeight());
            }
            int[] at = new int[2], base = new int[2];
            source.getLocationOnScreen(at);
            root.getLocationOnScreen(base);
            copy.setTranslationX(at[0] - base[0] - copy.getLeft());
            copy.setTranslationY(at[1] - base[1] - copy.getTop());
            copy.setAlpha(view.getAlpha());
            if (stride > 0f)
                copy.setScrollX((int) ((SystemClock.uptimeMillis() - started) * DP_PER_SECOND * density / 1000f % stride));
            view.setTransitionAlpha(copy.getWidth() > 0 && copy.getLayout() != null ? 0f : 1f);
            root.postInvalidateOnAnimation();
        }

        void stop() {
            if (hiding != null && Build.VERSION.SDK_INT >= 29) hiding.setTransitionAlpha(1f);
            hiding = null;
            if (copy != null && copy.getParent() instanceof ViewGroup) ((ViewGroup) copy.getParent()).removeView(copy);
            copy = null;
        }
    }

    private final java.util.Set<View> widened = new java.util.HashSet<>();

    // Bề rộng do ConstraintLayout đặt (dừng trước cụm nút), nên đo và đặt lại trước khi vẽ.
    private void widen(View view, boolean wide, int width) {
        if (wide && view.getWidth() < width && view.getHeight() > 0) {
            view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(view.getHeight(), View.MeasureSpec.EXACTLY));
            view.layout(view.getLeft(), view.getTop(), view.getLeft() + width, view.getBottom());
            widened.add(view);
        } else if (!wide && widened.remove(view)) {
            view.requestLayout();
        }
    }

    private View previewList, previewGradients;

    // Màn hình ngang: ẩn lời xem trước khi chưa mở tab lời; khi mở thì cắt để không đè lên tên bài.
    private void managePreview(Activity a) {
        View decor = a.getWindow().getDecorView();
        View list = CanvasStage.isWide(a) && title.isShown() ? find(a, decor, "lyrics_main_content") : null;
        View gradients = list == null ? null : find(a, decor, "recycler_view_gradients");
        if (previewList != null && previewList != list) {
            previewList.setClipBounds(null);
            previewList.setVisibility(View.VISIBLE);
            if (previewGradients != null) previewGradients.setAlpha(1f);
        }
        previewList = list;
        previewGradients = gradients;
        if (list == null) return;
        View button = find(a, decor, "player_lyrics");
        boolean open = button != null && (button.isSelected() || button.isActivated());
        list.setVisibility(open ? View.VISIBLE : View.INVISIBLE);
        if (gradients != null) gradients.setAlpha(open ? 1f : 0f);
        if (!open) return;
        int[] top = new int[2], name = new int[2];
        list.getLocationOnScreen(top);
        title.getLocationOnScreen(name);
        boolean sameColumn = name[0] < top[0] + list.getWidth() && name[0] + title.getWidth() > top[0];
        int room = name[1] - top[1];
        list.setClipBounds(sameColumn && room > 0 && room < list.getHeight()
            ? new android.graphics.Rect(0, 0, list.getWidth(), room) : null);
    }

    private static WeakReference<View> shownLyric = new WeakReference<>(null);

    static boolean onLyric(float rawX, float rawY) {
        View view = shownLyric.get();
        if (view == null || !view.isShown()) return false;
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return rawX >= at[0] && rawX < at[0] + view.getWidth() && rawY >= at[1] && rawY < at[1] + view.getHeight();
    }

    private void matchTitleFont() {
        TextView source = textIn(title);
        if (source == null || lyric.getTypeface() == source.getTypeface()) return;
        lyric.setTypeface(source.getTypeface());
        lyric.setLetterSpacing(source.getLetterSpacing());
        lyric.getPaint().setFakeBoldText(source.getPaint().isFakeBoldText());
        lyric.setFontVariationSettings(source.getFontVariationSettings());
    }

    private static TextView textIn(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = textIn(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    // Nút yêu thích và tuỳ chọn nằm trong cùng khối "player_action_buttons" với tên bài,
    // nên dời nguyên khối đó thay vì dò từng nút theo vị trí (dễ bỏ sót nút yêu thích).
    private void moveButtons(Activity a, ViewGroup container, ViewGroup root, float titleBottom, float d) {
        if ((buttons.isEmpty() || !buttons.get(0).isAttachedToWindow())
                && SystemClock.uptimeMillis() >= nextSearch) {
            nextSearch = SystemClock.uptimeMillis() + 500;
            buttons.clear();
            View bar = find(a, container, "player_action_buttons");
            if (bar == null) bar = find(a, root, "player_action_buttons");
            if (bar != null) buttons.add(bar);
        }
        if (buttons.isEmpty()) return;
        View bar = buttons.get(0);
        if (offset == 0f) {
            bar.setTranslationY(0f);
            return;
        }
        unclip(bar, root);
        // Đo trực tiếp mỗi khung hình để khớp đúng tâm nút với tâm tiêu đề, không giả định
        // khoảng lệch tự nhiên giữa hai khối bằng với khoảng tiêu đề đã được nâng lên (offset).
        int[] titleAt = new int[2], barAt = new int[2];
        title.getLocationOnScreen(titleAt);
        bar.getLocationOnScreen(barAt);
        float titleCenter = titleAt[1] + title.getHeight() / 2f;
        float barNaturalCenter = barAt[1] - bar.getTranslationY() + bar.getHeight() / 2f;
        bar.setTranslationY(titleCenter - barNaturalCenter);
    }

    // Có mốc từng chữ thì sáng dần theo chữ, không thì sáng cả dòng.
    private void show(List<Lyrics.Line> lines) {
        MediaSession session = PlayerGestures.session.get();
        PlaybackState state = session == null ? null : session.getController().getPlaybackState();
        if (state == null) return;
        long position = state.getPosition();
        if (state.getState() == PlaybackState.STATE_PLAYING)
            position += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime()) * state.getPlaybackSpeed() * app.voidhack.extension.applemusic.effects.FxSpeed.current());
        int index = -1;
        while (index + 1 < lines.size() && lines.get(index + 1).time <= position) index++;
        if (index != shownLine) {
            shownLine = index;
            lineAt = SystemClock.uptimeMillis();
            lyricShift = 0f;
            if (lyric != null) lyric.shift(0);
        }
        if (index < 0 || lines.get(index).text.isEmpty()) {
            lyric.setText("♪");
            lyric.setTextColor(0x99FFFFFF);
            lyricShift = 0f;
            lyric.shift(0);
            return;
        }
        Lyrics.Line line = lines.get(index);
        int sung = line.words == null ? line.text.length() : 0;
        if (line.words != null)
            for (long[] word : line.words)
                if (word[0] <= position) sung = Math.max(sung, (int) Math.min(word[1], line.text.length()));
        SpannableString text = new SpannableString(line.text);
        text.setSpan(new ForegroundColorSpan(Color.WHITE), 0, sung, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        lyric.setTextColor(0x80FFFFFF);
        if (!TextUtils.equals(text, lyric.getText()) || sung != lyricSung) {
            lyricSung = sung;
            lyric.setText(text);
        }
        scrollLyric(lines, index, position, sung);
    }

    /** A line wider than the screen drifts sideways, following the words or else the line's time. */
    private void scrollLyric(List<Lyrics.Line> lines, int index, long position, int sung) {
        Lyrics.Line line = lines.get(index);
        int width = lyric.getMaxWidth();
        // The extra room keeps the slanted last letter from being cut.
        float full = lyric.getPaint().measureText(line.text) + lyric.getTextSize() * 0.3f;
        float overflow = full - width;
        float target = 0f;
        if (overflow > 0f) {
            if (line.words != null) {
                target = lyric.getPaint().measureText(line.text, 0, sung) - width * 0.6f;
            } else {
                long end = index + 1 < lines.size() ? lines.get(index + 1).time : line.time + 4000;
                float progress = (position - line.time - 600f) / Math.max(1f, end - line.time - 1500f);
                target = overflow * progress;
            }
            target = Math.max(0f, Math.min(overflow, target));
        }
        lyricShift += (target - lyricShift) * 0.15f;
        lyric.shift(Math.round(lyricShift));
        if (Math.abs(target - lyricShift) > 0.5f) lyric.postInvalidateOnAnimation();
    }

    /** TextView scrolls itself back to the start after a layout; only shift() may move this one. */
    private static final class LyricView extends TextView {
        private int shift;

        LyricView(Context context) { super(context); }

        void shift(int value) {
            shift = value;
            super.scrollTo(value, 0);
        }

        @Override public void scrollTo(int x, int y) {
            super.scrollTo(shift, y);
        }
    }

    private static View find(Activity a, View in, String name) {
        int id = Ids.of(a, name);
        return id == 0 ? null : in.findViewById(id);
    }

    private void unclip(ViewGroup root) {
        unclip(title, root);
        unclip(subtitle, root);
    }

    private void unclip(View view, ViewGroup root) {
        for (ViewParent p = view.getParent(); p instanceof ViewGroup; p = p.getParent()) {
            ViewGroup group = (ViewGroup) p;
            if (!unclipped.containsKey(group)) {
                unclipped.put(group, group.getClipChildren());
                group.setClipChildren(false);
            }
            if (group == root) break;
        }
    }

    private void clipAgain() {
        for (Map.Entry<ViewGroup, Boolean> e : unclipped.entrySet()) e.getKey().setClipChildren(e.getValue());
        unclipped.clear();
    }

    private void reset() {
        titleRun.stop();
        subtitleRun.stop();
        for (View view : widened) view.requestLayout();
        widened.clear();
        for (View view : new View[] {title, subtitle}) {
            if (view == null) continue;
            view.setTranslationX(0f);
            view.setTranslationY(0f);
        }
        removeThumb();
        art = 0f;
        for (View button : buttons) button.setTranslationY(0f);
        buttons.clear();
        clipAgain();
        offset = 0f;
    }
}
