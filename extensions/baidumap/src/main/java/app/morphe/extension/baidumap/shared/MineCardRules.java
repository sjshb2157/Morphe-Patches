package app.morphe.extension.baidumap.shared;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class MineCardRules {
    private static final Set<String> KNOWN_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "banner", "goldCoin", "dxmFinance", "gold", "voice", "oldVoice",
        "car", "carLogo", "sport", "contribution", "userOperation", "customService"
    )));

    private MineCardRules() {}

    public static Set<String> knownIds() {
        return KNOWN_IDS;
    }
}
