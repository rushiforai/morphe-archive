package app.template.extension.zalo.update;

import android.content.Context;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.schedule.ScheduleTour;
import app.template.extension.zalo.translate.TranslateTour;
import app.template.extension.zalo.vault.VaultTour;

/**
 * The What's new registry: the highlighted features shown once, as a carousel, the first time an APK
 * patched with them is opened (see {@link WhatsNewPrompt}). Only features worth a tour go here; the
 * full list of changes is the release-notes page at the end of the carousel.
 *
 * <p><b>Adding a feature:</b> one {@link #add} call below, newest first. Give it a new, never reused
 * {@code id} (a shipped id is "seen" on devices; reusing it hides the new entry). Say which patch it
 * needs: the {@code SearchIndex} key of its settings row ("Try it" then opens that row), and/or
 * {@link Entry#patch} with the {@code buglog.Patch} id for a feature without a row; with neither it
 * always shows. Its {@link Screen} plays by itself, on a loop; build it from the feature's own views
 * with sample data. {@code WhatsNewTest} checks the texts and keys.
 */
final class WhatsNew {
    private WhatsNew() { }

    /** Makes the picture of an entry, drawn 220dp high. It takes no touches. */
    interface Screen {
        View create(Context context, boolean dark, boolean vietnamese);
    }

    static final class Entry {
        final String id;
        /** A Nezumi icon name, without the {@code nezumi_ic_} prefix. */
        final String icon;
        /** {@code SearchIndex} key of the feature's settings row, or null. */
        final String settingsKey;
        /** {@code buglog.Patch} id the entry needs, or null. */
        String patchId;
        final Screen screen;
        private final String titleVi;
        private final String titleEn;
        private final String bodyVi;
        private final String bodyEn;
        private final String captionVi;
        private final String captionEn;

        Entry(String id, String icon, String settingsKey, Screen screen, String titleVi, String titleEn,
                String bodyVi, String bodyEn, String captionVi, String captionEn) {
            this.id = id;
            this.icon = icon;
            this.settingsKey = settingsKey;
            this.screen = screen;
            this.titleVi = titleVi;
            this.titleEn = titleEn;
            this.bodyVi = bodyVi;
            this.bodyEn = bodyEn;
            this.captionVi = captionVi;
            this.captionEn = captionEn;
        }

        /** Shown only when the patch {@code id} was applied. */
        Entry patch(String id) {
            patchId = id;
            return this;
        }

        String title(boolean vietnamese) {
            return vietnamese ? titleVi : titleEn;
        }

        String body(boolean vietnamese) {
            return vietnamese ? bodyVi : bodyEn;
        }

        /** Under the picture: what it shows, also for screen readers, which skip the picture. */
        String caption(boolean vietnamese) {
            return vietnamese ? captionVi : captionEn;
        }
    }

    /** Newest first: the carousel shows them in this order, at most {@link WhatsNewPrompt#MAX_ENTRIES}. */
    static final List<Entry> ALL = new ArrayList<>();

    private static Entry add(Entry entry) {
        ALL.add(entry);
        return entry;
    }

    static {
        add(new Entry("schedule_messages", "calendar", "schedule_messages", ScheduleTour::new,
            "Hẹn giờ gửi", "Scheduled messages",
            "Hẹn gửi tin nhắn, tệp, ảnh và video, một lần hoặc lặp lại, kể cả khi đã đóng Zalo.",
            "Send messages, files, photos and videos at a time you choose, once or repeating, even with Zalo closed.",
            "Tin nhắn và tệp: bấm ⋯ rồi chọn Hẹn giờ gửi. Ảnh và video: giữ nút Gửi.",
            "Text and files: tap ⋯, then Schedule message. Photos and videos: hold Send."));
        add(new Entry("translate_with_google", "translate", "translate_with_google", TranslateTour::new,
            "Dịch tin nhắn", "Message translation",
            "Dịch tin nhắn ngay trong chat bằng Google, sang 22 ngôn ngữ. Tin được dịch sẽ gửi tới Google.",
            "Translate messages right in the chat with Google, into 22 languages. Translated messages are sent to Google.",
            "Bấm để đổi giữa bản dịch và tin gốc, hoặc bật tự động dịch cho từng chat.",
            "Tap to switch between the translation and the original, or translate a chat automatically."));
        add(new Entry("backup_vault", "storage", "vault_status", VaultTour::new,
            "Kho sao lưu", "Backup vault",
            "Xem Chat File Keeper đã lưu gì trên S3, mở lại hoặc dọn bớt tệp ngay trong Zalo.",
            "See what Chat File Keeper keeps on S3, open files again or clean them up, right in Zalo.",
            "Xem dung lượng bằng biểu đồ, lọc và mở lại tệp, xoá những tệp không cần nữa.",
            "See your storage in charts, filter and open files, delete the ones you no longer need."));
    }
}
