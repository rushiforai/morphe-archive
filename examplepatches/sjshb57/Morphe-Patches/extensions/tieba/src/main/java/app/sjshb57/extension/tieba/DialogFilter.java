package app.sjshb57.extension.tieba;

import android.net.Uri;

import java.util.regex.Pattern;

public final class DialogFilter {
    private static final String POPUPS = "://tieba.baidu.com/mo/q/hybrid/popups?";
    private static final Pattern PROMOTIONS = Pattern.compile(
            "dialoginternal://(operateNew|homeLiveRemind|newGod|jointGameToastTip|"
                    + "homeTopicBubble|frsWishingLights)([/?#].*)?|"
                    + "https?://tieba[.]baidu[.]com/mo/q/(hybrid-business-ad/618adPopup|"
                    + "hybrid-main-frs/shopGuidePopup|hybrid-usergrow-activity/anniv23GuidePopup)([?#].*)?");

    private DialogFilter() {}

    public static boolean isPromotion(String url) {
        if (url == null) return false;
        if (url.startsWith("https" + POPUPS) || url.startsWith("http" + POPUPS)) {
            return "god-invite".equals(Uri.parse(url).getQueryParameter("page"));
        }
        return PROMOTIONS.matcher(url).matches();
    }
}
