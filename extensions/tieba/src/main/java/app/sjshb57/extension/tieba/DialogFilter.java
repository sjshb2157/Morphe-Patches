package app.sjshb57.extension.tieba;

import java.util.regex.Pattern;

public final class DialogFilter {
    private static final Pattern PROMOTIONS = Pattern.compile(
            "dialoginternal://(operateNew|homeLiveRemind|newGod|jointGameToastTip|"
                    + "homeTopicBubble|frsWishingLights)([/?#].*)?|"
                    + "https?://tieba[.]baidu[.]com/mo/q/hybrid/popups[?]page=god-invite([&#].*)?|"
                    + "https?://tieba[.]baidu[.]com/mo/q/(hybrid-business-ad/618adPopup|"
                    + "hybrid-main-frs/shopGuidePopup|hybrid-usergrow-activity/anniv23GuidePopup)([?#].*)?");

    private DialogFilter() {}

    public static boolean isPromotion(String url) {
        return url != null && PROMOTIONS.matcher(url).matches();
    }
}
