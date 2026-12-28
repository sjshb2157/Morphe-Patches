package app.sjshb57.extension.tieba;

import android.webkit.WebView;

public final class WebPromotionFilter {
    private static final String PREFIX = "https://tieba.baidu.com/mo/q/";

    private WebPromotionFilter() {}

    private static boolean hideSearchPromotions() {
        return false;
    }

    private static boolean hideForumPromotions() {
        return false;
    }

    public static void filter(WebView view, String url) {
        if (view == null || url == null) return;
        String css;
        if (hideSearchPromotions() && url.startsWith(PREFIX + "hybrid-usergrow-search/searchGlobal")) {
            css = "#colligate-yscroller .index-feed-cards:is(.banner-card,.offical-subscribe-card){display:none!important}";
        } else if (hideForumPromotions() && url.startsWith(PREFIX + "hybrid-main-forumtab/mainPage")) {
            css = ".forum-album-wrapper>.item-forum:has(>.operational-card-wrapper)"
                    + "{height:0!important;min-height:0!important;margin:0!important;overflow:hidden;visibility:hidden}";
        } else {
            return;
        }
        view.evaluateJavascript("(function(){if(document.getElementById('morphe-tieba-style'))return;"
                + "var s=document.createElement('style');s.id='morphe-tieba-style';"
                + "s.textContent='" + css + "';document.head.appendChild(s)})()", null);
    }
}
