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

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.widget.Toast;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

public final class LocketHistoryScrapbook {
    private static final String TAG = "LocketHistoryScrapbook";
    private static final int SAVE_REQUEST = 0x4C53;
    private static final AtomicReference<Export> ACTIVE = new AtomicReference<>();

    private LocketHistoryScrapbook() {}

    public static void show(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        if (ACTIVE.get() != null) {
            toast(activity, "locket.scrapbook_busy");
            return;
        }

        ZoneId zone = ZoneId.systemDefault();
        Locale locale = Locale.forLanguageTag(LocketStrings.language());
        Map<YearMonth, List<LocketHistoryMoment>> months =
                groupByMonth(LocketHistoryBridge.getLastIndexedMomentsSnapshot(), zone);
        if (months.isEmpty()) {
            toast(activity, "locket.scrapbook_empty");
            return;
        }

        List<YearMonth> choices = new ArrayList<>(months.keySet());
        DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", locale);
        String[] labels = choices.stream()
                .map(month -> month.format(monthFormat) + " · " + months.get(month).size())
                .toArray(String[]::new);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(LocketStrings.t("locket.scrapbook_choose_month"))
                .setItems(labels, (ignored, position) -> {
                    YearMonth month = choices.get(position);
                    chooseFormat(activity, month, month.format(monthFormat), months.get(month), zone, locale);
                })
                .setNegativeButton(LocketStrings.t("locket.cancel"), null)
                .show();
        LocketUiKit.trackDialogForLifecycle(activity, dialog);
    }

    static Map<YearMonth, List<LocketHistoryMoment>> groupByMonth(List<LocketHistoryMoment> moments, ZoneId zone) {
        Map<YearMonth, List<LocketHistoryMoment>> result = new TreeMap<>(Comparator.reverseOrder());
        Set<String> seen = new HashSet<>();
        for (LocketHistoryMoment moment : moments) {
            if (moment == null || moment.dateSeconds <= 0 || moment.dateSeconds > Long.MAX_VALUE / 1000L) continue;
            // History uses actual capture time, irrespective of the displayed-date override.
            YearMonth month = YearMonth.from(Instant.ofEpochSecond(moment.dateSeconds).atZone(zone));
            if (!moment.uid.isEmpty() && !seen.add(moment.uid)) continue;
            result.computeIfAbsent(month, ignored -> new ArrayList<>()).add(moment);
        }
        for (List<LocketHistoryMoment> month : result.values()) {
            month.sort(Comparator.comparingLong(moment -> moment.dateSeconds));
        }
        return result;
    }

    private static void chooseFormat(Activity activity, YearMonth month, String label,
            List<LocketHistoryMoment> moments, ZoneId zone, Locale locale) {
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(label)
                .setMessage(LocketStrings.t("locket.scrapbook_scope"))
                .setPositiveButton(LocketStrings.t("locket.scrapbook_html"), (ignored, which) ->
                        pickDestination(activity, new Export(month, label, moments, zone, locale, true)))
                .setNeutralButton(LocketStrings.t("locket.scrapbook_pdf"), (ignored, which) ->
                        pickDestination(activity, new Export(month, label, moments, zone, locale, false)))
                .setNegativeButton(LocketStrings.t("locket.cancel"), null)
                .show();
        LocketUiKit.trackDialogForLifecycle(activity, dialog);
    }

    @SuppressWarnings("deprecation")
    private static void pickDestination(Activity activity, Export export) {
        if (!ACTIVE.compareAndSet(null, export)) {
            toast(activity, "locket.scrapbook_busy");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(export.html ? "text/html" : "application/pdf")
                .putExtra(Intent.EXTRA_TITLE, "Locket-Scrapbook-" + export.month + (export.html ? ".html" : ".pdf"));
        try {
            activity.startActivityForResult(intent, SAVE_REQUEST);
        } catch (RuntimeException error) {
            ACTIVE.compareAndSet(export, null);
            toast(activity, "locket.scrapbook_picker_failed");
        }
    }

    /** Routes only the scrapbook document picker result from the patched activity. */
    public static boolean handleActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (requestCode != SAVE_REQUEST) return false;
        Export export = ACTIVE.get();
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            ACTIVE.compareAndSet(export, null);
            return true;
        }
        Context context = activity.getApplicationContext();
        Uri destination = data.getData();
        if (export == null) {
            removeIncompleteDocument(context.getContentResolver(), destination);
            toast(context, "locket.scrapbook_failed");
            return true;
        }
        toast(context, "locket.scrapbook_preparing");
        new Thread(() -> writeExport(context, destination, export), "locket-scrapbook-export").start();
        return true;
    }

    private static void writeExport(Context context, Uri destination, Export export) {
        File staged = null;
        ContentResolver resolver = context.getContentResolver();
        boolean saved = false;
        try {
            staged = File.createTempFile("locket-scrapbook-", ".part", context.getCacheDir());
            LocketScrapbookDocument.write(context, staged, export.label, export.moments,
                    export.zone, export.locale, export.html);
            try (OutputStream output = resolver.openOutputStream(destination, "wt")) {
                if (output == null) throw new IOException("Scrapbook destination could not be opened");
                Files.copy(staged.toPath(), output);
            }
            saved = true;
        } catch (IOException | RuntimeException error) {
            LocketLogger.w(TAG, "Scrapbook export failed", error);
        } finally {
            if (!saved) removeIncompleteDocument(resolver, destination);
            if (staged != null) staged.delete();
            ACTIVE.compareAndSet(export, null);
            String message = saved ? "locket.scrapbook_saved" : "locket.scrapbook_failed";
            new Handler(Looper.getMainLooper()).post(() -> toast(context, message));
        }
    }

    private static void removeIncompleteDocument(ContentResolver resolver, Uri destination) {
        try {
            DocumentsContract.deleteDocument(resolver, destination);
        } catch (IOException | RuntimeException ignored) {
            // Some providers only grant write access to the newly created document.
        }
    }

    private static void toast(Context context, String key) {
        Toast.makeText(context, LocketStrings.t(key), Toast.LENGTH_LONG).show();
    }

    private static final class Export {
        final YearMonth month;
        final String label;
        final List<LocketHistoryMoment> moments;
        final ZoneId zone;
        final Locale locale;
        final boolean html;

        Export(YearMonth month, String label, List<LocketHistoryMoment> moments, ZoneId zone, Locale locale,
                boolean html) {
            this.month = month;
            this.label = label;
            this.moments = moments;
            this.zone = zone;
            this.locale = locale;
            this.html = html;
        }
    }
}
