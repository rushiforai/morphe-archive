/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Toast;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.locket.ui.LocketIcons;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectProxy;

public final class LocketChatExport {
    private static final String TAG = "LocketChatExport";
    private static final int SAVE_REQUEST = 0x4C54;
    private static final int POLL_MS = 200;
    private static final int PAGE_TIMEOUT_MS = 30_000;
    private static final AtomicReference<Document> PENDING = new AtomicReference<>();
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss");

    private static final class Document {
        private final LocketChatExportSource.Snapshot snapshot;
        private final LocketChatTranscript.Format format;

        Document(LocketChatExportSource.Snapshot snapshot, LocketChatTranscript.Format format) {
            this.snapshot = snapshot;
            this.format = format;
        }

        LocketChatExportSource.Snapshot snapshot() { return snapshot; }
        LocketChatTranscript.Format format() { return format; }
    }

    private LocketChatExport() {}

    /** Installs the action with the conversation composable's DisposableEffect lifecycle. */
    public static void bind(Object vm, Object composer) {
        try {
            ClassLoader loader = composer.getClass().getClassLoader();
            Class<?> effects = Reflect.loadClass("jf8", loader, false);
            Class<?> disposal = Reflect.loadClass("el4", loader, false);
            Class<?> composerType = composer.getClass();
            Object localContext = Reflect.field(
                    Reflect.loadClass("dz", loader, false), "b").getStatic();
            ReflectMethod consume = Reflect.method(
                    composerType, "k", Reflect.loadClass("n4c", loader, false));
            Activity activity = LocketUiKit.findActivity((Context) consume.invoke(composer, localContext));
            ReflectMethod effect = Reflect.method(effects, "g", Object.class, Function1.class, composerType);
            effect.invoke(null, vm, (Function1<Object, Object>) scope -> {
                Action action = new Action(activity, vm);
                Object onDispose = ReflectProxy.newProxy(loader, disposal, (proxy, method, args) -> {
                    if ("a".equals(method.getName())) action.detach();
                    return null;
                });
                try {
                    action.attach();
                } catch (RuntimeException error) {
                    LocketLogger.w(TAG, "Could not show chat export action", error);
                }
                return onDispose;
            }, composer);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not bind chat export action", error);
        }
    }

    /** Receives the stock group pagination cursor and terminal flags alongside its UI state. */
    public static void rememberGroupPage(Object state, Object row) {
        try {
            LocketChatExportSource.rememberGroupPage(state, row);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not read group paging state", error);
        }
    }

    private static final class Action {
        private final Activity activity;
        private final Object vm;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable poll = this::advance;
        private ImageButton button;
        private AlertDialog dialog;
        private LocketChatExportSource source;
        private LocketChatTranscript.Format format;
        private Pagination pagination;

        Action(Activity activity, Object vm) {
            this.activity = activity;
            this.vm = vm;
        }

        void attach() {
            if (!LocketUiKit.isActivityAlive(activity)) return;
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;

            button = new ImageButton(activity);
            String label = LocketStrings.t("locket.chat_export");
            button.setContentDescription(label);
            button.setTooltipText(label);
            button.setImageDrawable(LocketIcons.create("ic_save",
                    activity.getResources().getDisplayMetrics().density, 0xD6FFFFFF));
            int size = LocketUiKit.dp(activity, 36);
            int padding = LocketUiKit.dp(activity, 8);
            button.setPadding(padding, padding, padding, padding);
            button.setBackground(LocketUiKit.roundedRect(0x1FFFFFFF, size / 2,
                    Math.max(1, LocketUiKit.dp(activity, 1)), 0x2EFFFFFF));
            button.setElevation(LocketUiKit.dp(activity, 8));
            button.setOnClickListener(view -> chooseFormat());

            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
            layout.setMarginEnd(LocketUiKit.dp(activity, 12));
            layout.topMargin = LocketUiKit.dp(activity, 10);
            button.setOnApplyWindowInsetsListener((view, insets) -> {
                int[] position = new int[2];
                content.getLocationInWindow(position);
                int statusTop = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).top;
                int topMargin = LocketUiKit.dp(activity, 10) + Math.max(0, statusTop - position[1]);
                if (layout.topMargin != topMargin) {
                    layout.topMargin = topMargin;
                    view.setLayoutParams(layout);
                }
                return insets;
            });
            ((FrameLayout) content).addView(button, layout);
            button.requestApplyInsets();
        }

        void detach() {
            closeDialog();
            if (button != null && button.getParent() instanceof ViewGroup) {
                ((ViewGroup) button.getParent()).removeView(button);
            }
            button = null;
        }

        private void chooseFormat() {
            if (PENDING.get() != null) {
                toast(activity, "locket.chat_export_busy");
                return;
            }
            LocketChatTranscript.Format[] choices = LocketChatTranscript.Format.values();
            dialog = new AlertDialog.Builder(activity)
                    .setTitle(LocketStrings.t("locket.chat_export"))
                    .setItems(new String[] {"TXT", "JSON"}, (ignored, which) -> collect(choices[which]))
                    .setNegativeButton(LocketStrings.t("locket.cancel"), null)
                    .create();
            LocketUiKit.showIfAlive(activity, dialog);
        }

        private void collect(LocketChatTranscript.Format format) {
            try {
                source = new LocketChatExportSource(vm, "d87".equals(vm.getClass().getName()));
                this.format = format;
                pagination = new Pagination(SystemClock.elapsedRealtime());
                dialog = new AlertDialog.Builder(activity)
                        .setTitle(LocketStrings.t("locket.chat_export"))
                        .setMessage(LocketStrings.t("locket.chat_export_loading"))
                        .setNegativeButton(LocketStrings.t("locket.cancel"), (ignored, which) -> closeDialog())
                        .setOnCancelListener(ignored -> closeDialog())
                        .create();
                if (LocketUiKit.showIfAlive(activity, dialog)) advance();
            } catch (Throwable error) {
                fail(error);
            }
        }

        private void advance() {
            if (dialog == null || !dialog.isShowing() || !LocketUiKit.isActivityAlive(activity)) return;
            try {
                LocketChatExportSource.Page page = source.read();
                switch (pagination.next(page, SystemClock.elapsedRealtime())) {
                    case MORE:
                        source.loadOlder();
                        break;
                    case WAIT:
                        break;
                    case COMPLETE:
                        if (page.messages().isEmpty()) {
                            closeDialog();
                            toast(activity, "locket.chat_export_empty");
                        } else {
                            LocketChatExportSource.Snapshot snapshot = source.snapshot(page);
                            closeDialog();
                            pickDestination(activity, new Document(snapshot, format));
                        }
                        return;
                    case FAILED:
                        fail(null);
                        return;
                }
                handler.postDelayed(poll, POLL_MS);
            } catch (Throwable error) {
                fail(error);
            }
        }

        private void closeDialog() {
            handler.removeCallbacks(poll);
            if (dialog != null) dialog.dismiss();
            dialog = null;
            source = null;
            pagination = null;
        }

        private void fail(Throwable error) {
            closeDialog();
            if (error != null) LocketLogger.w(TAG, "Could not load conversation for export", error);
            toast(activity, "locket.chat_export_incomplete");
        }
    }

    static final class Pagination {
        enum Step { WAIT, MORE, COMPLETE, FAILED }

        private final Set<Object> requestedCursors = new HashSet<>();
        private long deadline;

        Pagination(long now) {
            deadline = now + PAGE_TIMEOUT_MS;
        }

        Step next(LocketChatExportSource.Page page, long now) {
            if (page.failed()) return Step.FAILED;
            if (!page.loading()) {
                if (page.complete()) return Step.COMPLETE;
                if (page.canLoadMore() && requestedCursors.add(page.cursor())) {
                    deadline = now + PAGE_TIMEOUT_MS;
                    return Step.MORE;
                }
            }
            return now >= deadline ? Step.FAILED : Step.WAIT;
        }
    }

    @SuppressWarnings("deprecation")
    private static void pickDestination(Activity activity, Document document) {
        if (!PENDING.compareAndSet(null, document)) {
            toast(activity, "locket.chat_export_busy");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(document.format().mimeType)
                .putExtra(Intent.EXTRA_TITLE, "Locket-Chat-" + FILE_TIME.format(LocalDateTime.now())
                        + document.format().suffix);
        try {
            activity.startActivityForResult(intent, SAVE_REQUEST);
        } catch (RuntimeException error) {
            PENDING.compareAndSet(document, null);
            toast(activity, "locket.chat_export_failed");
        }
    }

    public static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (requestCode != SAVE_REQUEST) return;
        Document document = PENDING.getAndSet(null);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Context context = activity.getApplicationContext();
        Uri destination = data.getData();
        new Thread(() -> save(context, destination, document), "locket-chat-export").start();
    }

    private static void save(Context context, Uri destination, Document document) {
        ContentResolver resolver = context.getContentResolver();
        String status = "locket.chat_export_failed";
        try {
            if (document == null) throw new IOException("Missing export after document picker");
            LocketChatTranscript transcript = document.snapshot().transcript();
            OutputStream stream = resolver.openOutputStream(destination, "wt");
            if (stream == null) throw new IOException("Chat export destination could not be opened");
            try (Writer writer = new OutputStreamWriter(stream, StandardCharsets.UTF_8)) {
                transcript.write(writer, document.format());
            }
            status = "locket.chat_export_saved";
        } catch (Exception error) {
            LocketLogger.w(TAG, "Could not write chat export", error);
            try {
                DocumentsContract.deleteDocument(resolver, destination);
            } catch (IOException | RuntimeException ignored) {
                // Some providers grant write access only.
            }
        }
        String message = status;
        new Handler(Looper.getMainLooper()).post(() -> toast(context, message));
    }

    private static void toast(Context context, String key) {
        Toast.makeText(context, LocketStrings.t(key), Toast.LENGTH_LONG).show();
    }
}
