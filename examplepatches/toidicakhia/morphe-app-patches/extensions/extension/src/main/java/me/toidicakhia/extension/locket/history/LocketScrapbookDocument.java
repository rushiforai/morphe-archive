/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Base64OutputStream;
import android.util.Size;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import me.toidicakhia.extension.locket.LocketStrings;

final class LocketScrapbookDocument {
    private static final long MAX_IMAGE_BYTES = 16L * 1024 * 1024;
    private static final long MAX_VIDEO_BYTES = 32L * 1024 * 1024;
    private static final long MAX_EMBEDDED_VIDEO_BYTES = 128L * 1024 * 1024;
    private static final int PDF_WIDTH = 595;
    private static final int PDF_HEIGHT = 842;
    private static final int PDF_MARGIN = 36;
    private static final int PDF_CARD_WIDTH = 253;
    private static final int PDF_CARD_HEIGHT = 225;
    private static final int PDF_CARDS_PER_PAGE = 6;
    private static final int INK = 0xFF302820;
    private static final int MUTED = 0xFF65574A;
    private static final int PAPER = 0xFFF5F1EA;

    private LocketScrapbookDocument() {}

    static void write(Context context, File target, String month, List<LocketHistoryMoment> moments,
            ZoneId zone, Locale locale, boolean html) throws IOException {
        DateTimeFormatter dates = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(locale).withZone(zone);
        Map<String, LocketBookmarksStore.BookmarkEntry> bookmarks = new HashMap<>();
        for (LocketBookmarksStore.BookmarkEntry entry : LocketBookmarksStore.listBookmarks(context)) {
            bookmarks.put(entry.canonicalUid, entry);
        }
        File scratch = File.createTempFile("locket-scrapbook-media-", ".part", context.getCacheDir());
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(target))) {
            if (html) {
                writeHtml(out, month, moments, dates, locale, bookmarks, scratch);
            } else {
                writePdf(out, month, moments, dates, bookmarks, scratch);
            }
        } finally {
            scratch.delete();
        }
    }

    static void writeHtml(OutputStream out, String month, List<LocketHistoryMoment> moments,
            DateTimeFormatter dates, Locale locale, Map<String, LocketBookmarksStore.BookmarkEntry> bookmarks,
            File scratch) throws IOException {
        String title = LocketStrings.t("locket.scrapbook_title") + " · " + month;
        html(out, "<!doctype html>\n<html lang=\"" + escapeHtml(locale.getLanguage()) + "\"><head>"
                + "<meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; "
                + "img-src data:; media-src data:; style-src 'unsafe-inline'\">"
                + "<title>" + escapeHtml(title) + "</title>");
        html(out, """
                <style>
                *{box-sizing:border-box}body{margin:auto;max-width:74rem;padding:2rem 1rem;
                  background:#f5f1ea;color:#302820;font:1rem/1.5 system-ui,sans-serif}
                header{border-bottom:1px solid #d9cbbc;margin-bottom:1.5rem}
                h1{font:700 clamp(2rem,6vw,4rem)/1.12 Georgia,serif;margin:0}
                header p,small{color:#65574a}main{display:grid;gap:1rem;
                  grid-template-columns:repeat(auto-fit,minmax(min(100%,17rem),1fr))}
                article{min-width:0;border-radius:.6rem;background:#fff;padding:.8rem;break-inside:avoid;
                  overflow-wrap:anywhere;align-self:start}
                img,video,.placeholder{width:100%;aspect-ratio:1;object-fit:contain;
                  background:#f5f1ea;border-radius:.35rem;display:block}
                .placeholder{display:grid;place-items:center;text-align:center;padding:1rem;color:#65574a}
                h2{font-size:1rem;margin:.6rem 0 0}article p{white-space:pre-wrap;margin:.4rem 0 0}
                @media print{body{background:white;padding:0}main{grid-template-columns:repeat(2,1fr)}}
                </style></head><body>
                """);
        html(out, "<header><h1>" + escapeHtml(month) + "</h1><p>" + escapeHtml(LocketStrings.t("locket.scrapbook_title"))
                + " · " + escapeHtml(LocketStrings.t("locket.scrapbook_moment_count", moments.size())) + "</p></header><main>\n");
        long remainingVideoBytes = MAX_EMBEDDED_VIDEO_BYTES;
        for (LocketHistoryMoment moment : moments) {
            LocketBookmarksStore.BookmarkEntry bookmark = bookmarks.get(moment.uid);
            String sender = sender(moment);
            html(out, "<article>");
            Bitmap image = loadImage(moment, bookmark, scratch, 900);
            boolean video;
            try {
                video = moment.isVideo && loadVideo(moment, bookmark, scratch, remainingVideoBytes);
                if (video) {
                    remainingVideoBytes -= scratch.length();
                    html(out, "<video controls playsinline preload=\"none\" aria-label=\""
                            + escapeHtml(LocketStrings.t("locket.scrapbook_video")) + "\"");
                    if (image != null) {
                        html(out, " poster=\"");
                        writeJpegData(out, image);
                        html(out, "\"");
                    }
                    html(out, " src=\"data:video/mp4;base64,");
                    try (Base64OutputStream encoded = new Base64OutputStream(out, Base64.NO_WRAP | Base64.NO_CLOSE)) {
                        Files.copy(scratch.toPath(), encoded);
                    }
                    html(out, "\"></video>");
                } else if (image != null) {
                    html(out, "<img loading=\"lazy\" alt=\"\" src=\"");
                    writeJpegData(out, image);
                    html(out, "\">");
                } else {
                    html(out, "<div class=\"placeholder\">" + escapeHtml(LocketStrings.t("locket.scrapbook_media_missing")) + "</div>");
                }
            } finally {
                if (image != null) image.recycle();
            }
            Instant date = Instant.ofEpochSecond(moment.dateSeconds);
            html(out, "<h2 dir=\"auto\">" + escapeHtml(sender) + "</h2><small><time datetime=\"" + date + "\">"
                    + escapeHtml(dates.format(date)) + "</time>");
            if (moment.isVideo) {
                html(out, " · " + escapeHtml(video ? LocketStrings.t("locket.scrapbook_video")
                        : LocketStrings.t("locket.scrapbook_video_missing")));
            }
            html(out, "</small>");
            if (!moment.caption.isEmpty()) html(out, "<p dir=\"auto\">" + escapeHtml(moment.caption) + "</p>");
            if (hasOverlay(moment)) html(out, "<p dir=\"auto\">" + escapeHtml(moment.overlayText) + "</p>");
            html(out, "</article>\n");
        }
        html(out, "</main></body></html>\n");
    }

    private static void writePdf(OutputStream out, String month, List<LocketHistoryMoment> moments,
            DateTimeFormatter dates, Map<String, LocketBookmarksStore.BookmarkEntry> bookmarks, File scratch)
            throws IOException {
        int pageCount = (moments.size() + PDF_CARDS_PER_PAGE - 1) / PDF_CARDS_PER_PAGE;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        PdfDocument document = new PdfDocument();
        try {
            for (int pageNumber = 0; pageNumber < pageCount; pageNumber++) {
                PdfDocument.Page page = document.startPage(
                        new PdfDocument.PageInfo.Builder(PDF_WIDTH, PDF_HEIGHT, pageNumber + 1).create());
                try {
                    Canvas canvas = page.getCanvas();
                    drawText(canvas, month, PDF_MARGIN, 28, 520, 29, INK, true, 1);
                    drawText(canvas, LocketStrings.t("locket.scrapbook_title") + " · " + LocketStrings.t("locket.scrapbook_moment_count", moments.size()),
                            PDF_MARGIN, 63, 520, 11, MUTED, false, 1);
                    int first = pageNumber * PDF_CARDS_PER_PAGE;
                    int count = Math.min(PDF_CARDS_PER_PAGE, moments.size() - first);
                    for (int slot = 0; slot < count; slot++) {
                        LocketHistoryMoment moment = moments.get(first + slot);
                        Bitmap image = loadImage(moment, bookmarks.get(moment.uid), scratch, 350);
                        drawCard(canvas, paint, moment, image, dates, slot);
                    }
                    drawText(canvas, (pageNumber + 1) + " / " + pageCount,
                            PDF_MARGIN, PDF_HEIGHT - 35, 100, 9, MUTED, false, 1);
                } finally {
                    document.finishPage(page);
                }
            }
            document.writeTo(out);
        } finally {
            document.close();
        }
    }

    private static void drawCard(Canvas canvas, Paint paint, LocketHistoryMoment moment, Bitmap image,
            DateTimeFormatter dates, int slot) {
        int x = PDF_MARGIN + slot % 2 * (PDF_CARD_WIDTH + 17);
        int y = 86 + slot / 2 * (PDF_CARD_HEIGHT + 10);
        paint.setColor(PAPER);
        canvas.drawRoundRect(x, y, x + PDF_CARD_WIDTH, y + PDF_CARD_HEIGHT, 5, 5, paint);
        int imageHeight = 149;
        if (image != null) {
            float scale = Math.min((float) (PDF_CARD_WIDTH - 16) / image.getWidth(),
                    (float) imageHeight / image.getHeight());
            float width = image.getWidth() * scale;
            float height = image.getHeight() * scale;
            float left = x + (PDF_CARD_WIDTH - width) / 2;
            float top = y + 7 + (imageHeight - height) / 2;
            canvas.drawBitmap(image, null, new RectF(left, top, left + width, top + height), paint);
        } else {
            drawText(canvas, LocketStrings.t("locket.scrapbook_media_missing"), x + 12, y + 72, PDF_CARD_WIDTH - 24, 11, MUTED, false, 2);
        }
        int textWidth = PDF_CARD_WIDTH - 24;
        String date = dates.format(Instant.ofEpochSecond(moment.dateSeconds));
        if (moment.isVideo) date += " · " + LocketStrings.t("locket.scrapbook_video");
        drawText(canvas, sender(moment), x + 12, y + 160, textWidth, 11, INK, true, 1);
        drawText(canvas, date, x + 12, y + 175, textWidth, 9, MUTED, false, 1);
        String caption = moment.caption;
        if (hasOverlay(moment)) caption = caption.isEmpty() ? moment.overlayText : caption + "\n" + moment.overlayText;
        drawText(canvas, caption, x + 12, y + 189, textWidth, 9, INK, false, 3);
    }

    private static void drawText(Canvas canvas, String value, int x, int y, int width, int size,
            int color, boolean bold, int lines) {
        if (value.isEmpty()) return;
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        paint.setColor(color);
        paint.setTextSize(size);
        StaticLayout layout = StaticLayout.Builder.obtain(value, 0, value.length(), paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .setMaxLines(lines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build();
        canvas.save();
        canvas.translate(x, y);
        layout.draw(canvas);
        canvas.restore();
    }

    private static Bitmap loadImage(LocketHistoryMoment moment, LocketBookmarksStore.BookmarkEntry bookmark,
            File scratch, int maxEdge) {
        if (bookmark != null) {
            File cached = LocketBookmarksStore.resolveLocalMediaFile(null, bookmark.localImagePath);
            Bitmap image = decodeImage(cached, maxEdge);
            if (image != null) return image;
        }
        String url = moment.thumbnailUrl;
        if (url.isEmpty() && bookmark != null) url = bookmark.thumbnailUrl;
        return download(url, scratch, MAX_IMAGE_BYTES) ? decodeImage(scratch, maxEdge) : null;
    }

    private static Bitmap decodeImage(File file, int maxEdge) {
        if (file == null || file.length() > MAX_IMAGE_BYTES) return null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                return ImageDecoder.decodeBitmap(ImageDecoder.createSource(file), (decoder, info, source) -> {
                    Size size = info.getSize();
                    float ratio = Math.min(1f, (float) maxEdge / Math.max(size.getWidth(), size.getHeight()));
                    decoder.setTargetSize(Math.max(1, Math.round(size.getWidth() * ratio)),
                            Math.max(1, Math.round(size.getHeight() * ratio)));
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    decoder.setMemorySizePolicy(ImageDecoder.MEMORY_POLICY_LOW_RAM);
                });
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), options);
            if (options.outWidth <= 0 || options.outHeight <= 0) return null;
            options.inJustDecodeBounds = false;
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > maxEdge) {
                options.inSampleSize *= 2;
            }
            return BitmapFactory.decodeFile(file.getPath(), options);
        } catch (IOException | RuntimeException ignored) {
            return null;
        }
    }

    private static boolean loadVideo(LocketHistoryMoment moment, LocketBookmarksStore.BookmarkEntry bookmark,
            File scratch, long remainingBytes) {
        long limit = Math.min(MAX_VIDEO_BYTES, remainingBytes);
        if (limit < 12) return false;
        if (bookmark != null) {
            File cached = LocketBookmarksStore.resolveLocalMediaFile(null, bookmark.localVideoPath);
            if (cached != null && cached.length() <= limit) {
                try (InputStream in = new FileInputStream(cached); OutputStream out = new FileOutputStream(scratch)) {
                    if (LocketGallerySaver.copyBoundedNonEmpty(in, out, limit, false) && isMp4(scratch, limit)) {
                        return true;
                    }
                } catch (IOException ignored) {
                    // The bookmark may have been removed while the export was running.
                }
            }
        }
        String url = moment.videoUrl;
        if (url.isEmpty() && bookmark != null) url = bookmark.videoUrl;
        return download(url, scratch, limit) && isMp4(scratch, limit);
    }

    private static boolean isMp4(File file, long limit) {
        if (file == null || file.length() < 12 || file.length() > limit) return false;
        try (DataInputStream input = new DataInputStream(new FileInputStream(file))) {
            input.readInt(); // ISO base media file box size
            return input.readInt() == 0x66747970; // ftyp
        } catch (IOException ignored) {
            return false;
        }
    }

    private static boolean download(String url, File scratch, long limit) {
        if (url.isEmpty()) return false;
        HttpURLConnection connection = null;
        try {
            connection = LocketVipStore.openValidatedMediaConnection(url, 8_000, 15_000);
            if (connection == null || connection.getResponseCode() != HttpURLConnection.HTTP_OK
                    || connection.getContentLengthLong() > limit) return false;
            try (InputStream in = connection.getInputStream(); OutputStream out = new FileOutputStream(scratch)) {
                return LocketGallerySaver.copyBoundedNonEmpty(in, out, limit, false);
            }
        } catch (IOException | RuntimeException ignored) {
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static void writeJpegData(OutputStream out, Bitmap image) throws IOException {
        html(out, "data:image/jpeg;base64,");
        try (Base64OutputStream encoded = new Base64OutputStream(out, Base64.NO_WRAP | Base64.NO_CLOSE)) {
            if (!image.compress(Bitmap.CompressFormat.JPEG, 85, encoded)) {
                throw new IOException("Could not encode scrapbook image");
            }
        }
    }

    private static void html(OutputStream out, String value) throws IOException {
        out.write(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static boolean hasOverlay(LocketHistoryMoment moment) {
        return !moment.overlayText.isEmpty() && !moment.overlayText.equals(moment.caption);
    }

    private static String sender(LocketHistoryMoment moment) {
        if (moment.isOwn) return LocketStrings.t("locket.scrapbook_you");
        String name = moment.resolvedDisplayName();
        return name.isEmpty() || (moment.senderName.isEmpty() && name.equals(moment.authorUid))
                ? LocketStrings.t("locket.scrapbook_unknown_sender") : name;
    }
}
