/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.text.DateFormat;
import java.util.Date;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.actions.FileSizes;
import app.hushpinterest.extension.pinterest.actions.PinFacts;
import app.hushpinterest.extension.pinterest.ads.ModelFields;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Puts the day a pin was posted under its title when the pin is opened. Pinterest sends that date
 * with every pin and never shows it. The title module holds the title row alone, side by side, so
 * the line turns it into a column first; a module laid out any other way gets no line. Show image
 * size shares the line, so the two read side by side and each works without the other. It shows
 * the picture's width and height, its file size, both, or the file a download saves ({@link #SIZE_SHOWS}),
 * with its file type.
 */
public final class PostedDate {
    private PostedDate() {}

    /** Marks the one line this adds, so a module that takes another pin updates it instead of adding a second. */
    static final String LINE_TAG = "hushpinterest_posted_date";

    /** The id Pinterest gives the title row's chevron, the one that opens the pin's description. */
    static final String TITLE_CHEVRON = "closeup_metadata_expand_chevron";

    /** The pin's JSON name for the time it was posted. */
    static final String CREATED_AT = "created_at";

    /** 2009-01-01 UTC, before Pinterest's first pin. An earlier time is a placeholder, not a date. */
    static final long EARLIEST = 1_230_768_000_000L;

    /** Room for a phone clock that runs a little behind the server's. */
    private static final long CLOCK_SLACK = 24L * 60 * 60 * 1000;

    /** The line's two parts, in the order they read. */
    private static final int DATE = 0, SIZE = 1;

    /** What goes between the line's parts, and between a picture's width and height. */
    private static final char DOT = (char) 0xB7, TIMES = (char) 0xD7;

    /** Below this a picture's megapixels would read as nothing. */
    private static final double SMALLEST_MEGAPIXELS = 0.1;

    /** What each line holds now, so one part can change without losing the other. Main thread only. */
    private static final Map<TextView, String[]> PARTS = new WeakHashMap<>();

    /**
     * What Show image size puts on the line (#55), one of {@link #SHOWS}. Empty is the width and
     * height alone. A file size is for the copy Pinterest sends the app, the same one the width and
     * height describe, which can be smaller than the original upload. The line starts with Original
     * when that copy is the original. The original choice (#67) reads the start of the file a
     * download saves instead, the original when the media host has it, as Media details' Check the
     * file does.
     */
    public static final StringSetting SIZE_SHOWS = new StringSetting("hushpinterest_image_size_shows", "", false, false);
    public static final String FILE_SIZE = "file";
    public static final String BOTH = "both";
    public static final String ORIGINAL = "original";
    public static final String[] SHOWS = {"", FILE_SIZE, BOTH, ORIGINAL};

    /** Bytes in a kilobyte and a megabyte, the decimal units Android's own file sizes use. */
    private static final long KB = 1000, MB = 1000 * 1000;

    /**
     * The address each title module waits on a file size for, so an answer that comes back after
     * the module took another pin is dropped. Main thread only.
     */
    private static final Map<LinearLayout, String> WAITING = new WeakHashMap<>();

    /**
     * Called as the closeup's title module takes its pin, ahead of Pinterest's own update. Off,
     * paused or with no usable date, the date leaves the line and nothing else changes.
     */
    public static void show(View module, Object pin) {
        try {
            if (!(module instanceof LinearLayout)) return;
            Date posted = UiHooks.enabled(FamilyNames.SHOW_POSTED_DATE, Settings.SHOW_POSTED_DATE) ? posted(pin) : null;
            String text = posted == null ? null : text(posted);
            if (update((LinearLayout) module, DATE, text, FamilyNames.SHOW_POSTED_DATE, "posted date")) {
                HookStatus.counted(FamilyNames.SHOW_POSTED_DATE, "posted date shown");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_POSTED_DATE, "posted date line", failure);
        }
    }

    /**
     * Called at the same moment for the picture's size. Off, paused, for a video or for a pin that
     * came without sizes, the size leaves the line and nothing else changes. A file size not known
     * yet is asked for, and its part of the line fills in when the media host answers.
     */
    public static void showSize(View module, Object pin) {
        try {
            if (!(module instanceof LinearLayout)) return;
            LinearLayout layout = (LinearLayout) module;
            WAITING.remove(layout);
            int[] size = UiHooks.enabled(FamilyNames.SHOW_IMAGE_SIZE, Settings.SHOW_IMAGE_SIZE) ? PinFacts.imageSize(pin) : null;
            String url = size == null ? null : PinFacts.imageUrl(pin);
            // An address off Pinterest's media host is never asked about, so that pin shows its width and height.
            String shows = url == null ? "" : sizeShows();
            boolean original = size != null && PinFacts.original(pin);
            String type = PinFacts.imageType(pin);
            if (ORIGINAL.equals(shows)) {
                showFile(layout, pin, size, type, url, original);
                return;
            }
            long bytes = shows.isEmpty() ? -1 : FileSizes.known(url);
            String text = size == null ? null : labeled(sizeLine(size, type, shows, bytes), original);
            if (update(layout, SIZE, text, FamilyNames.SHOW_IMAGE_SIZE, "image size")) {
                HookStatus.counted(FamilyNames.SHOW_IMAGE_SIZE, "image size shown");
            }
            if (shows.isEmpty() || bytes >= 0) return;
            WAITING.put(layout, url);
            FileSizes.ask(url, found -> {
                if (!url.equals(WAITING.get(layout))) return;
                WAITING.remove(layout);
                if (!UiHooks.enabled(FamilyNames.SHOW_IMAGE_SIZE, Settings.SHOW_IMAGE_SIZE)) return;
                if (update(layout, SIZE, labeled(sizeLine(size, type, shows, found), original), FamilyNames.SHOW_IMAGE_SIZE, "image size")) {
                    HookStatus.counted(FamilyNames.SHOW_IMAGE_SIZE, "file size shown");
                }
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_IMAGE_SIZE, "image size line", failure);
        }
    }

    /**
     * The original choice (#67): the size of the file a download saves, read from its start. Until
     * that answers, the line shows the copy Pinterest sent, so a host that can't be reached leaves
     * what the other choices show.
     */
    private static void showFile(LinearLayout layout, Object pin, int[] size, @Nullable String type, String url,
                                 boolean original) {
        FileSizes.Checked file = FileSizes.knownFile(pin, url);
        String text = file != null ? fileLine(file) : labeled(join(sizeText(size), typeText(type)), original);
        if (update(layout, SIZE, text, FamilyNames.SHOW_IMAGE_SIZE, "image size")) {
            HookStatus.counted(FamilyNames.SHOW_IMAGE_SIZE, "image size shown");
        }
        if (file != null) return;
        WAITING.put(layout, url);
        FileSizes.checkFile(pin, url, found -> {
            if (!url.equals(WAITING.get(layout))) return;
            WAITING.remove(layout);
            if (!UiHooks.enabled(FamilyNames.SHOW_IMAGE_SIZE, Settings.SHOW_IMAGE_SIZE)) return;
            if (update(layout, SIZE, fileLine(found), FamilyNames.SHOW_IMAGE_SIZE, "image size")) {
                HookStatus.counted(FamilyNames.SHOW_IMAGE_SIZE, found.original ? "original size shown" : "checked size shown");
            }
        });
    }

    /** A checked file's width and height, megapixels, type and file size when known, marked when it's the original. */
    static String fileLine(FileSizes.Checked file) {
        return labeled(join(sizeText(new int[] {file.width, file.height}), typeText(file.type),
                file.bytes < 0 ? null : fileSizeText(file.bytes)), file.original);
    }

    /** JPEG, PNG, WebP or GIF as they are, on their own in a line that reads right to left. Null for no type. */
    @Nullable
    private static String typeText(@Nullable String type) {
        return type == null ? null : L10n.isolate(type);
    }

    /** The parts there are, in order, with a dot between them. */
    private static String join(String... parts) {
        StringBuilder text = new StringBuilder();
        for (String part : parts) {
            if (part == null) continue;
            if (text.length() > 0) text.append(' ').append(DOT).append(' ');
            text.append(part);
        }
        return text.toString();
    }

    /** [text] marked as the original upload's when [original], else as it is. */
    @Nullable
    static String labeled(@Nullable String text, boolean original) {
        return text == null || !original ? text : L10n.f("Original %s", text);
    }

    /** What Show image size puts on the line, one of {@link #SHOWS}. Empty while paused. */
    static String sizeShows() {
        String shows = Utils.settingsReady() ? SIZE_SHOWS.get() : "";
        return FILE_SIZE.equals(shows) || BOTH.equals(shows) || ORIGINAL.equals(shows) ? shows : "";
    }

    /**
     * The size part for [shows], with [bytes] the file size or -1 while it isn't known. A file size
     * alone is null until it is, and both read as the width and height until then. The file's [type]
     * comes ahead of the file size, so nothing on the line moves when that arrives.
     */
    @Nullable
    static String sizeLine(int[] size, @Nullable String type, String shows, long bytes) {
        if (FILE_SIZE.equals(shows)) return bytes < 0 ? null : join(typeText(type), fileSizeText(bytes));
        return join(sizeText(size), typeText(type), BOTH.equals(shows) && bytes >= 0 ? fileSizeText(bytes) : null);
    }

    /** Kilobytes, at least one, under a megabyte, else megabytes to one decimal, in decimal units. */
    static String fileSizeText(long bytes) {
        long kilobytes = Math.max(1, Math.round(bytes / (double) KB));
        String text = kilobytes < KB
                ? String.format(L10n.locale(), "%d kB", kilobytes)
                : String.format(L10n.locale(), "%.1f MB", bytes / (double) MB);
        return L10n.isolate(text);
    }

    /** Sets one part of the line, adding the line when there's something to show. True when it shows. */
    private static boolean update(LinearLayout layout, int part, @Nullable String text, String family, String what) {
        TextView line = line(layout);
        if (text == null) {
            if (line != null) render(line, part, null);
            return false;
        }
        if (line == null) line = add(layout, family, what);
        if (line == null) return false;
        render(line, part, text);
        return true;
    }

    private static void render(TextView line, int part, @Nullable String text) {
        String[] parts = PARTS.get(line);
        if (parts == null) {
            parts = new String[2];
            PARTS.put(line, parts);
        }
        parts[part] = text;
        String date = parts[DATE], size = parts[SIZE];
        if (date == null && size == null) {
            line.setVisibility(View.GONE);
            return;
        }
        line.setText(date == null ? size : size == null ? date : date + " " + DOT + " " + size);
        line.setVisibility(View.VISIBLE);
    }

    /** Width by height, then the megapixels unless the picture is too small for them to mean anything. */
    static String sizeText(int[] size) {
        String text = String.format(L10n.locale(), "%d %c %d", size[0], TIMES, size[1]);
        double megapixels = size[0] * (double) size[1] / 1_000_000d;
        if (megapixels >= SMALLEST_MEGAPIXELS) text += " " + DOT + " " + String.format(L10n.locale(), "%.1f MP", megapixels);
        return L10n.isolate(text);
    }

    /** When [pin] was posted, or null when it carries no date or one that can't be right. */
    @Nullable
    static Date posted(@Nullable Object pin) {
        if (pin == null) return null;
        Object value = ModelFields.read(ModelFields.of(pin.getClass()), pin, CREATED_AT);
        if (!(value instanceof Date)) return null;
        long at = ((Date) value).getTime();
        return at < EARLIEST || at > System.currentTimeMillis() + CLOCK_SLACK ? null : (Date) value;
    }

    /**
     * The day alone, written the way the language HushPinterest shows writes dates, in the phone's
     * time zone. No "Posted" in front, which keeps the line short (#47).
     */
    static String text(Date posted) {
        return L10n.isolate(DateFormat.getDateInstance(DateFormat.MEDIUM, L10n.locale()).format(posted));
    }

    @Nullable
    static TextView line(ViewGroup layout) {
        for (int i = 0; i < layout.getChildCount(); i++) {
            View child = layout.getChildAt(i);
            if (child instanceof TextView && LINE_TAG.equals(child.getTag())) return (TextView) child;
        }
        return null;
    }

    /**
     * Adds the line under the title row, in the row's text color and font at a smaller size, lined
     * up with the row's padding. Null when the module holds anything besides the row.
     */
    @Nullable
    private static TextView add(LinearLayout layout, String family, String what) {
        if (layout.getChildCount() != 1) {
            HookStatus.counted(family, what + " skipped: title module holds more than its row");
            return null;
        }
        View row = layout.getChildAt(0);
        // 14.43.0 merged the title module with the translation toggle's module, so the same update
        // runs for both. Only the title row carries the chevron that opens the description.
        if (!holdsTitleChevron(row)) {
            HookStatus.counted(family, what + " skipped: module holds no title row");
            return null;
        }
        TextView line = new TextView(layout.getContext());
        line.setTag(LINE_TAG);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        line.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        TextView title = firstText(row);
        if (title != null) {
            line.setTextColor(title.getTextColors());
            line.setTypeface(Typeface.create(title.getTypeface(), Typeface.NORMAL));
        }
        line.setAlpha(0.7f);
        float density = layout.getResources().getDisplayMetrics().density;
        line.setPaddingRelative(row.getPaddingStart(), 0, row.getPaddingEnd(), Math.round(8 * density));
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return line;
    }

    private static boolean holdsTitleChevron(View row) {
        int id = ResourceUtils.getIdentifier(row.getContext(), ResourceType.ID, TITLE_CHEVRON);
        return id != 0 && row.findViewById(id) != null;
    }

    /** The first text view in [view], depth first: the pin's title in the title row. */
    @Nullable
    private static TextView firstText(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            TextView found = firstText(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }
}
