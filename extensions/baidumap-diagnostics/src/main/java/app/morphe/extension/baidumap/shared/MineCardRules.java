package app.morphe.extension.baidumap.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Shared Mine card rules and ID registry. */
public final class MineCardRules {
    private static final Set<String> KNOWN_IDS = collectKnownIds();

    private MineCardRules() {}

    public enum Rule {
        BANNER("活动横幅", "banner"), DAILY_REWARDS("天天领钱", "goldCoin"),
        FINANCE("金融服务", "dxmFinance"), CAMPAIGNS("热门活动", "gold"),
        VOICE("热门语音", "voice", "oldVoice"), CAR("我的车", "car"),
        CAR_LOGOS("导航车标", "carLogo"), SPORTS("百度运动", "sport"),
        CONTRIBUTION("全民共建", "contribution"), PROMOTIONS("运营推广", "userOperation"),
        CUSTOMER_SERVICE("客服中心", "customService");

        public final String label;
        private final String[] ids;
        Rule(String label, String... ids) {
            this.label = label;
            this.ids = ids;
        }
    }

    /** UI recommendation only; never implicitly applied to input. */
    public static EnumSet<Rule> recommendedSelection() {
        EnumSet<Rule> result = EnumSet.allOf(Rule.class);
        result.remove(Rule.CAR);
        return result;
    }

    public static Set<String> knownIds() {
        return KNOWN_IDS;
    }

    private static Set<String> collectKnownIds() {
        Set<String> result = new HashSet<>();
        for (Rule rule : Rule.values()) {
            Collections.addAll(result, rule.ids);
        }
        return Collections.unmodifiableSet(result);
    }

    /** Selection and optional runtime settings are independent. Missing settings retain selection. */
    public static List<String> preview(List<String> cards, Set<Rule> selected, Set<Rule> disabled) {
        if (cards == null || selected == null || disabled == null) throw new NullPointerException();
        Set<String> hidden = new HashSet<>();
        for (Rule rule : Rule.values()) {
            if (selected.contains(rule) && !disabled.contains(rule)) {
                Collections.addAll(hidden, rule.ids);
            }
        }
        List<String> result = new ArrayList<>(cards.size());
        for (String id : cards) if (!hidden.contains(id)) result.add(id);
        return Collections.unmodifiableList(result);
    }
}
