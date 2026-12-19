package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.function.Consumer;

/** Hosts the shared calendar over the native sheet. Only Apply commits a choice. */
final class FeedCalendar {
    private static WeakReference<Activity> host = new WeakReference<>(null);

    private FeedCalendar() {}

    static void bind(View view) {
        Activity activity = SignedOutEntry.findActivity(view.getContext());
        if (activity != null && activity != host.get()) host = new WeakReference<>(activity);
    }

    static Activity activity() { return host.get(); }

    static boolean available() {
        Activity activity = host.get();
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    static void show(String title, DateSheet.Choice choice, Consumer<DateSheet.Choice> commit) {
        Activity activity = host.get();
        if (!available() || activity == null) return;
        FrameLayout root = new FrameLayout(activity);
        DateSheet sheet = new DateSheet(activity, root);
        Dialog dialog = new Dialog(activity) {
            @Override public void cancel() {
                sheet.handleBack();
                if (!sheet.isOpen()) super.cancel();
            }
        };
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setDimAmount(0);
        sheet.show(title, choice, LocalDate.of(2005, 6, 1), LocalDate.now(), new DateSheet.Callback() {
            @Override public void onDateApplied(DateSheet.Choice dates) {
                dialog.dismiss();
                commit.accept(dates);
            }
            @Override public void onDateDismissed() { dialog.dismiss(); }
        });
        dialog.show();
        window.setLayout(-1, -1);
    }

    static boolean matches(DateSheet.Choice choice, long seconds) {
        if (choice == null) return true;
        if (seconds <= 0) return false;
        LocalDate date = Instant.ofEpochSecond(seconds).atZone(ZoneId.systemDefault()).toLocalDate();
        switch (choice.mode) {
            case BEFORE: return date.isBefore(choice.first());
            case AFTER: return date.isAfter(choice.first());
            case BETWEEN: return !date.isBefore(choice.first()) && !date.isAfter(choice.end);
            default: return choice.days.contains(date);
        }
    }

    static String label(DateSheet.Choice choice) {
        DateTimeFormatter format = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT);
        String first = choice.first().format(format);
        switch (choice.mode) {
            case BEFORE: return "Before " + first;
            case AFTER: return "After " + first;
            case BETWEEN: return first + " – " + choice.end.format(format);
            default: return first + (choice.days.size() > 1 ? " +" + (choice.days.size() - 1) : "");
        }
    }
}
