package app.patchlab.extension.bale;

import android.util.Log;

import java.util.List;
import java.util.Locale;

import ir.nasim.b51;
import ir.nasim.bv7;
import ir.nasim.fbo;
import ir.nasim.fqf;
import ir.nasim.fxe;
import ir.nasim.gap;
import ir.nasim.hap;
import ir.nasim.j55;
import ir.nasim.kse;
import ir.nasim.o17;
import ir.nasim.p0;
import ir.nasim.vef;

/**
 * Keeps deleted and edited messages readable in Bale 10.05.08.
 *
 * <p>Both hooks run while incoming server updates are converted, before the app applies them.
 * Changes are written back through the app's own "message content changed" path, so the chat,
 * the open conversation and quoted copies update the same way they do for a real edit. Text is
 * only ever appended, which keeps the offsets of mentions, links and formatting valid.
 */
public final class BaleMessages {
    private static final String TAG = "PatchlabBale";

    private BaleMessages() {
    }

    /**
     * Called instead of deleting messages that someone else deleted. Each message that is still on
     * this phone and has text or a caption gets a "deleted" line; others are kept unchanged.
     */
    public static void onRemoteDelete(hap update) {
        try {
            if (update == null || update.a == null || update.b == null) return;
            fxe messages = core().q();
            j55 store = messages.q1(update.a);
            List<?> rids = update.b;
            List<?> dates = update.c;
            String marker = deletedLabel();
            for (int index = 0; index < rids.size(); index++) {
                long rid = ((Number) rids.get(index)).longValue();
                Long date = dates != null && index < dates.size()
                        ? Long.valueOf(((Number) dates.get(index)).longValue()) : null;
                kse message = o17.V(store, date, rid);
                if (message == null) continue;
                p0 content = message.m();
                String text = textOf(content);
                if (text == null || text.endsWith(marker)) continue;
                b51 marked = p0.e(content, text.isEmpty() ? marker : text + "\n\n" + marker);
                if (marked == null) continue;
                messages.d0.k1(new gap(update.a, null, rid, date, marked, 0));
            }
        } catch (Throwable error) {
            Log.w(TAG, "Could not mark a deleted message", error);
        }
    }

    /**
     * Called with each incoming edit. When someone else changes the text of a message on this phone,
     * the previous text is kept below the new one.
     */
    public static gap onRemoteEdit(gap update) {
        try {
            if (update == null || update.a == null || update.e == null) return update;
            vef core = core();
            if (update.f != 0 && update.f == core.i.b) return update;
            kse previous = o17.V(core.q().q1(update.a), update.d, update.c);
            if (previous == null) return update;
            String before = textOf(previous.m());
            p0 edited = p0.i(update.e);
            String after = textOf(edited);
            if (before == null || after == null || before.isEmpty() || before.equals(after)) return update;
            b51 merged = p0.e(edited, after + "\n\n" + editedLabel() + "\n" + before);
            if (merged == null) return update;
            return new gap(update.a, update.b, update.c, update.d, merged, update.f);
        } catch (Throwable error) {
            Log.w(TAG, "Could not keep the text before an edit", error);
            return update;
        }
    }

    private static vef core() {
        return (vef) fqf.m.f.x;
    }

    /** Text of a text message or caption of a media message; null for other content. */
    private static String textOf(p0 content) {
        if (content instanceof fbo) {
            String text = ((fbo) content).b;
            return text != null ? text : "";
        }
        if (content instanceof bv7) {
            fbo caption = ((bv7) content).g;
            return caption != null && caption.b != null ? caption.b : "";
        }
        return null;
    }

    private static boolean persian() {
        return "fa".equals(Locale.getDefault().getLanguage());
    }

    static String deletedLabel() {
        return persian() ? "🗑 حذف شده" : "🗑 Deleted";
    }

    static String editedLabel() {
        return persian() ? "✏️ پیش از ویرایش:" : "✏️ Before edit:";
    }
}
