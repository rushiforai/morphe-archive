package app.template.extension.zalo.update;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The What's new registry: the highlighted features shown once, as a carousel, the first time an APK
 * patched with them is opened (see {@link WhatsNewPrompt}). Only features worth a tour go here; the
 * full list of changes is the release-notes page at the end of the carousel.
 *
 * <p><b>Adding a feature:</b> one {@link #add} call below, newest first. Give it a new, never reused
 * {@code id} (a shipped id is "seen" on devices; reusing it hides the new entry). Say which patch it
 * needs: the {@code SearchIndex} key of its settings row ("Try it" then opens that row), and/or
 * {@link Entry#patch} with the {@code buglog.Patch} id for a feature without a row; with neither it
 * always shows. Then 1 to 3 steps: {@link Entry#step} spotlights a slot of a {@link Mock} screen,
 * {@link Entry#compare} shows a screen before and after the patch with a drag handle. Draw mocks from
 * a real screenshot. {@code WhatsNewTest} checks all of this.
 */
final class WhatsNew {
    private WhatsNew() { }

    /** A drawn stand-in of a Zalo screen ({@link MockScreen}), and the parts of it a step may spotlight. */
    enum Mock {
        /** A conversation with a sent text and a sent PDF: header, the text bubble, the file bubble, the composer. */
        FILE_CHAT("header", "file", "input"),
        /** A Modern UI chat where a tap on a text message shows its send time under it, on a loop. */
        TIME_CHAT("message"),
        /** The built-in document viewer on a PDF: header, share, open with, a page, the page counter. */
        VIEWER("header", "share", "open_with", "page", "counter"),
        /** The chat media picker, full height: header, the gallery button, the grid, Original and send. */
        PICKER("header", "gallery", "grid", "send"),
        /** The "Open media with" chooser: the app list. */
        GALLERY_CHOOSER("list");

        final List<String> slots;

        Mock(String... slots) {
            this.slots = Collections.unmodifiableList(Arrays.asList(slots));
        }
    }

    static final class Step {
        /** The screen; null for the entry's own {@link Entry#mock}. */
        final Mock mock;
        /** The spotlighted slot; null on a compare step. */
        final String slot;
        /** Before and after the patch, split by a drag handle, instead of a spotlight. */
        final boolean compare;
        final String vi;
        final String en;

        Step(Mock mock, String slot, boolean compare, String vi, String en) {
            this.mock = mock;
            this.slot = slot;
            this.compare = compare;
            this.vi = vi;
            this.en = en;
        }

        String caption(boolean vietnamese) {
            return vietnamese ? vi : en;
        }
    }

    static final class Entry {
        final String id;
        /** A Nezumi icon name, without the {@code nezumi_ic_} prefix. */
        final String icon;
        /** {@code SearchIndex} key of the feature's settings row, or null. */
        final String settingsKey;
        /** {@code buglog.Patch} id the entry needs, or null. */
        String patchId;
        final Mock mock;
        private final String titleVi;
        private final String titleEn;
        private final String bodyVi;
        private final String bodyEn;
        final List<Step> steps = new ArrayList<>();

        Entry(String id, String icon, String settingsKey, Mock mock,
                String titleVi, String titleEn, String bodyVi, String bodyEn) {
            this.id = id;
            this.icon = icon;
            this.settingsKey = settingsKey;
            this.mock = mock;
            this.titleVi = titleVi;
            this.titleEn = titleEn;
            this.bodyVi = bodyVi;
            this.bodyEn = bodyEn;
        }

        /** Shown only when the patch {@code id} was applied. */
        Entry patch(String id) {
            patchId = id;
            return this;
        }

        /** Spotlights {@code slot} of the entry's screen. */
        Entry step(String slot, String vi, String en) {
            return step(mock, slot, vi, en);
        }

        /** Spotlights {@code slot} of {@code screen}. */
        Entry step(Mock screen, String slot, String vi, String en) {
            steps.add(new Step(screen, slot, false, vi, en));
            return this;
        }

        /** {@code screen} before (left) and after (right) the patch, with a drag handle between them. */
        Entry compare(Mock screen, String vi, String en) {
            steps.add(new Step(screen, null, true, vi, en));
            return this;
        }

        /** The screen of {@code step}. */
        Mock mockOf(Step step) {
            return step.mock != null ? step.mock : mock;
        }

        String title(boolean vietnamese) {
            return vietnamese ? titleVi : titleEn;
        }

        String body(boolean vietnamese) {
            return vietnamese ? bodyVi : bodyEn;
        }
    }

    /** Newest first: the carousel shows them in this order, at most {@link WhatsNewPrompt#MAX_ENTRIES}. */
    static final List<Entry> ALL = new ArrayList<>();

    private static Entry add(Entry entry) {
        ALL.add(entry);
        return entry;
    }

    static {
        add(new Entry("open_documents_in_app", "file", null, Mock.FILE_CHAT,
            "Mở tài liệu ngay trong Zalo", "Open documents in Zalo",
            "Tệp PDF, văn bản (TXT, JSON, CSV…) và HTML mở bằng trình xem có sẵn, không cần app khác.",
            "PDF, text (TXT, JSON, CSV…) and HTML files open in a built-in viewer, no other app needed."))
            .patch("open-documents-in-app")
            .step("file", "Chạm vào tệp trong chat để mở.", "Tap a file in the chat to open it.")
            .step(Mock.VIEWER, "counter", "Cuộn để đọc, chụm hoặc chạm đúp để phóng to.",
                "Scroll to read; pinch or double-tap to zoom.")
            .step(Mock.VIEWER, "open_with", "Cần app khác? Chia sẻ hoặc mở bằng app khác ở đây.",
                "Need another app? Share it or open it with another app here.");

        add(new Entry("custom_gallery_picker", "photo", null, Mock.PICKER,
            "Chọn ảnh từ app thư viện bạn thích", "Pick media from your gallery app",
            "Nút thư viện trong khung chọn ảnh luôn hiện và mở app bạn chọn thay cho Google Photos.",
            "The gallery button of the media picker is always there and opens the app you choose instead of Google Photos."))
            .patch("custom-gallery-picker")
            .step("gallery", "Kéo khung chọn ảnh lên rồi chạm nút này.", "Pull the media picker up, then tap this button.")
            .step(Mock.GALLERY_CHOOSER, "list", "Lần đầu, chọn app sẽ dùng. Ảnh chọn xong được thêm vào khung, gửi như thường.",
                "The first time, pick the app to use. Picked media joins the selection; send it as usual.")
            .step("gallery", "Nhấn giữ nút này để đổi app.", "Long-press this button to change the app.");

        add(new Entry("modern_ui", "chat", "modern_ui_chat", Mock.FILE_CHAT,
            "Modern UI", "Modern UI",
            "Giao diện chat gọn và hiện đại hơn: header phẳng, khung tin nhắn bo tròn, ô nhập dạng viên.",
            "A cleaner chat screen: flat header, rounded bubbles, a pill-shaped message field."))
            .compare(Mock.FILE_CHAT, "Kéo thanh ở giữa để so sánh trước và sau.", "Drag the middle handle to compare before and after.")
            .step(Mock.TIME_CHAT, "message", "Thời gian gửi được ẩn; chạm vào tin nhắn chữ để xem, chạm lần nữa để ẩn.",
                "Send times are hidden; tap a text message to see its time, tap again to hide it.");
    }
}
