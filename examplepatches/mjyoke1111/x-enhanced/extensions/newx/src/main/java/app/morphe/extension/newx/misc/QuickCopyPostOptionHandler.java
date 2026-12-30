package app.morphe.extension.newx.misc;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import androidx.annotation.Nullable;

import java.util.List;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.newx.utils.ToStringParser;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/**
 * Adds "Copy post text" and "Copy as Markdown" actions to the NewX post overflow menu.
 * Uses two dedicated handler classes because {@code PostOptionsPatch} indexes contributions by
 * handler descriptor.
 */
public final class QuickCopyPostOptionHandler {
    static final String SETTING_ID = "newx.post_actions_media.quick_copy_actions";
    private static final String URT_POST_CLASS = "com.x.models.timelines.items.UrtTimelinePost";

    private QuickCopyPostOptionHandler() {
    }

    public static final class CopyText {
        private static final String OPTION_NAME = NewXPostOptionActions.COPY_POST_TEXT_ACTION;

        private CopyText() {
        }

        public static List<?> addOption(List<?> groups) {
            return NewXPostOptions.addOption(groups, OPTION_NAME, isEnabled());
        }

        public static String labelFor(Object action, Object originalLabel) {
            if (NewXPostOptions.isAction(action, OPTION_NAME)) {
                return strOrFallback("piko_newx_post_option_copy_text", "Copy post text");
            }
            return originalLabel instanceof String ? (String) originalLabel : null;
        }

        public static boolean usesIcon(Object action) {
            return NewXPostOptions.isAction(action, OPTION_NAME);
        }

        public static boolean handleOptionAction(Object presenter, Object action) {
            if (!NewXPostOptions.isAction(action, OPTION_NAME)) return false;
            return handleCopy(presenter, false);
        }
    }

    public static final class CopyMarkdown {
        private static final String OPTION_NAME = NewXPostOptionActions.COPY_POST_MARKDOWN_ACTION;

        private CopyMarkdown() {
        }

        public static List<?> addOption(List<?> groups) {
            return NewXPostOptions.addOption(groups, OPTION_NAME, isEnabled());
        }

        public static String labelFor(Object action, Object originalLabel) {
            if (NewXPostOptions.isAction(action, OPTION_NAME)) {
                return strOrFallback("piko_newx_post_option_copy_markdown", "Copy as Markdown");
            }
            return originalLabel instanceof String ? (String) originalLabel : null;
        }

        public static boolean usesIcon(Object action) {
            return NewXPostOptions.isAction(action, OPTION_NAME);
        }

        public static boolean handleOptionAction(Object presenter, Object action) {
            if (!NewXPostOptions.isAction(action, OPTION_NAME)) return false;
            return handleCopy(presenter, true);
        }
    }

    private static boolean handleCopy(Object presenter, boolean asMarkdown) {
        try {
            NewXUtils.PresenterData presenterData = NewXUtils.findPresenterData(presenter, URT_POST_CLASS);
            Context context = presenterData.getContext();
            Object post = presenterData.getValue();
            if (context == null || post == null) {
                Utils.showToastShort(strOrFallback(
                        "piko_newx_quick_copy_no_post",
                        "Could not find the selected post"
                ));
                return true;
            }

            String text = extractPostText(post);
            String postDump = post.toString();
            String handle = NewXUtils.rawSourceScreenName(postDump);
            String postId = NewXUtils.rawSourcePostId(postDump);

            String payload;
            if (asMarkdown) {
                String rawUrl = buildPostUrl(handle, postId);
                String cleanUrl = rawUrl == null ? null : ShareUrlResolver.rewriteSharedUrl(rawUrl);
                payload = formatAsMarkdown(text, handle, cleanUrl);
            } else {
                payload = text == null ? "" : text.trim();
            }

            if (payload.isEmpty()) {
                Utils.showToastShort(strOrFallback(
                        "piko_newx_quick_copy_no_text",
                        "This post has no text to copy"
                ));
                return true;
            }

            copyToClipboard(context, payload);
            Utils.showToastShort(asMarkdown
                    ? strOrFallback("piko_newx_post_copied_markdown", "Copied as Markdown")
                    : strOrFallback("piko_newx_post_copied_text", "Post text copied"));
            return true;
        } catch (IllegalAccessException | RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to copy NewX post", exception);
            Utils.showToastShort(strOrFallback(
                    "piko_newx_quick_copy_failed",
                    "Could not copy post"
            ));
            return true;
        }
    }

    @Nullable
    static String extractPostText(@Nullable Object post) {
        if (post == null) return null;

        String dump = post.toString();
        String noteText = extractNotePostText(dump);
        if (noteText != null && !noteText.trim().isEmpty()) {
            return noteText.trim();
        }

        Object getterText = NewXUtils.invokeIfPresent(post, "getText");
        if (getterText == null) {
            try {
                java.lang.reflect.Method getter = post.getClass().getMethod("getText");
                getter.setAccessible(true);
                getterText = getter.invoke(post);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        if (getterText instanceof String text && !text.trim().isEmpty()) {
            return text.trim();
        }

        String parsed = ToStringParser.fieldValue(dump, "text");
        return parsed == null || parsed.trim().isEmpty() ? null : parsed.trim();
    }

    @Nullable
    private static String extractNotePostText(@Nullable String postDump) {
        if (postDump == null) return null;
        String notePost = ToStringParser.fieldValue(postDump, "notePost");
        if (notePost == null) return null;
        return ToStringParser.fieldValue(notePost, "text");
    }

    @Nullable
    static String buildPostUrl(@Nullable String handle, @Nullable String postId) {
        String cleanId = postId == null ? "" : postId.trim();
        if (cleanId.isEmpty()) return null;
        String cleanHandle = normalizeHandle(handle);
        if (cleanHandle != null) {
            return "https://x.com/" + cleanHandle + "/status/" + cleanId;
        }
        return "https://x.com/i/status/" + cleanId;
    }

    /**
     * Formats post text as a Markdown blockquote with author attribution:
     * {@code > text\n— [@handle](cleanUrl)}.
     */
    static String formatAsMarkdown(
            @Nullable String text,
            @Nullable String handle,
            @Nullable String cleanUrl
    ) {
        String trimmedText = text == null ? "" : text.replace("\r\n", "\n").replace('\r', '\n').trim();
        String cleanHandle = normalizeHandle(handle);
        String url = cleanUrl == null ? "" : cleanUrl.trim();

        StringBuilder out = new StringBuilder();
        if (!trimmedText.isEmpty()) {
            String[] lines = trimmedText.split("\n", -1);
            for (int index = 0; index < lines.length; index++) {
                if (index > 0) out.append('\n');
                String line = lines[index];
                if (line.isEmpty()) {
                    out.append('>');
                } else {
                    out.append("> ").append(line);
                }
            }
        }

        String attribution = buildAttribution(cleanHandle, url);
        if (!attribution.isEmpty()) {
            if (out.length() > 0) out.append('\n');
            out.append(attribution);
        }
        return out.toString();
    }

    private static String buildAttribution(@Nullable String cleanHandle, String url) {
        if (cleanHandle != null && !url.isEmpty()) {
            return "\u2014 [@" + cleanHandle + "](" + url + ")";
        }
        if (!url.isEmpty()) {
            return "\u2014 [" + url + "](" + url + ")";
        }
        if (cleanHandle != null) {
            return "\u2014 @" + cleanHandle;
        }
        return "";
    }

    @Nullable
    private static String normalizeHandle(@Nullable String handle) {
        if (handle == null) return null;
        String normalized = handle.trim();
        while (normalized.startsWith("@")) {
            normalized = normalized.substring(1).trim();
        }
        return normalized.isEmpty() ? null : normalized;
    }

    private static void copyToClipboard(Context context, String text) {
        ClipboardManager clipboard =
                (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            throw new IllegalStateException("Clipboard service unavailable");
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("Post", text));
    }

    private static boolean isEnabled() {
        return SettingsRegistry.getBooleanOrDefault(SETTING_ID, false);
    }

    private static String strOrFallback(String key, String fallback) {
        try {
            String value = StringRef.str(key);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }
}
