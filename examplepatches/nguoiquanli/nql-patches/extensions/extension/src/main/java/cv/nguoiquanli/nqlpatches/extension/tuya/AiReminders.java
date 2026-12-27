package cv.nguoiquanli.nqlpatches.extension.tuya;

import android.app.Notification;
import android.app.NotificationManager;
import cv.nguoiquanli.nqlpatches.extension.tuya.shared.Features;
import java.util.Locale;
import java.util.regex.Pattern;

public final class AiReminders {
    private static final Pattern WEEKLY = Pattern.compile(
        "\\bweekly task reminders?\\b|nhắc (?:nhở )?(?:công việc|nhiệm vụ) h[ằà]ng tuần|每周任务提醒");
    private static final Pattern AI = Pattern.compile(
        "\\b(?:tuya ai|ai assistant|ai agent|ai smart life|ai tasks?|ai features?|trợ lý ai|tính năng ai)\\b|ai助手|ai智能体");
    private static final Pattern OFFER = Pattern.compile(
        "\\b(?:try|discover|explore|meet|introducing|unlock|get started|check out|start using|learn more|reminder|dùng thử|khám phá|trải nghiệm|giới thiệu|bắt đầu)\\b|体验|试用");
    static boolean matches(String title, String body) {
        String text = (title+" "+body).toLowerCase(Locale.ROOT).replaceAll("[\\s_-]+"," ");
        return WEEKLY.matcher(text).find() || (AI.matcher(text).find() && OFFER.matcher(text).find());
    }
    private static boolean hide(Notification n) {
        if (n == null || n.extras == null || (n.flags & (Notification.FLAG_FOREGROUND_SERVICE |
                Notification.FLAG_ONGOING_EVENT)) != 0 || Notification.CATEGORY_ALARM.equals(n.category)
                || Notification.CATEGORY_CALL.equals(n.category) || Notification.CATEGORY_MESSAGE.equals(n.category)
                || Notification.CATEGORY_SERVICE.equals(n.category)) return false;
        try {
            return Features.on("nql_ai_reminders") && matches(
                    ""+n.extras.getCharSequence(Notification.EXTRA_TITLE,"")+" "+n.extras.getCharSequence(Notification.EXTRA_TITLE_BIG,""),
                    ""+n.extras.getCharSequence(Notification.EXTRA_TEXT,"")+" "+n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT,""));
        } catch (RuntimeException ignored) { return false; }
    }
    public static void post(NotificationManager manager,int id,Notification n) {
        if (!hide(n)) manager.notify(id,n);
    }
    public static void post(NotificationManager manager,String tag,int id,Notification n) {
        if (!hide(n)) manager.notify(tag,id,n);
    }
}
