package app.morphe.extension.baidumap.diagnostics;

import android.app.Activity;
import android.app.AlertDialog;
import android.util.Log;
import app.morphe.extension.baidumap.shared.MineCardRules;
import app.morphe.extension.baidumap.shared.MineCardRules.Rule;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

/** Offline sample preview; never reads or changes the live Talos page. */
final class MineCardPreview {
    private static final String[] SAMPLES = {
        "预置 userCore", "云端 userCore", "预置 userCenter", "云端 userCenter"
    };
    private static final String[][] CARDS = {
        {"header", "common", "loading", "contribution", "car", "gold", "voice", "oldVoice", "shop", "banner", "goldCoin", "carLogo", "customService"},
        {"header", "userOperation", "common", "loading", "contribution", "car", "gold", "voice", "oldVoice", "shop", "banner", "goldCoin", "dxmFinance", "carLogo", "sport", "customService"},
        {"header", "common", "order", "loading", "contribution", "car", "gold", "voice", "shop", "banner", "goldCoin", "tail"},
        {"header", "common", "order", "loading", "contribution", "car", "gold", "voice", "shop", "banner", "goldCoin", "tail"}
    };
    private static final Rule[] RULES = Rule.values();

    private MineCardPreview() {}

    static void show(Activity activity) {
        safely(activity, () -> new AlertDialog.Builder(activity)
            .setTitle("选择离线样本（非当前页面）")
            .setItems(SAMPLES, (dialog, which) -> choose(activity, which, MineCardRules.recommendedSelection()))
            .setNegativeButton("关闭", null)
            .show());
    }

    private static void choose(Activity activity, int sample, EnumSet<Rule> selected) {
        safely(activity, () -> {
            boolean[] checked = new boolean[RULES.length];
            String[] labels = new String[RULES.length];
            for (int i = 0; i < RULES.length; i++) {
                labels[i] = RULES[i].label;
                checked[i] = selected.contains(RULES[i]);
            }
            new AlertDialog.Builder(activity)
                .setTitle("预览隐藏规则：" + SAMPLES[sample])
                .setMultiChoiceItems(labels, checked, (dialog, which, enabled) -> {
                    if (enabled) selected.add(RULES[which]);
                    else selected.remove(RULES[which]);
                })
                .setPositiveButton("预览结果", (dialog, which) -> result(activity, sample, selected))
                .setNegativeButton("取消", null)
                .show();
        });
    }

    private static void result(Activity activity, int sample, EnumSet<Rule> selected) {
        safely(activity, () -> {
            List<String> original = Arrays.asList(CARDS[sample]);
            List<String> remaining = MineCardRules.preview(original, selected, Collections.emptySet());
            StringBuilder hidden = new StringBuilder();
            for (String card : original) {
                if (!remaining.contains(card)) {
                    if (hidden.length() > 0) hidden.append(", ");
                    hidden.append(card);
                }
            }
            new AlertDialog.Builder(activity)
                .setTitle("离线规则预览结果")
                .setMessage("样本：" + SAMPLES[sample] + "\n已选规则：" + selected.size()
                    + " / " + RULES.length + "\n样本类型：" + original.size() + " → " + remaining.size()
                    + "\n\n预览隐藏：" + (hidden.length() == 0 ? "无" : hidden.toString())
                    + "\n\n预览保留：" + remaining
                    + "\n\n仅为已知样本的规则计算，不代表实机可见性、布局或实际隐藏结果。选择不会保存，也不会改变百度地图设置。")
                .setNeutralButton("调整规则", (dialog, which) -> choose(activity, sample, selected))
                .setPositiveButton("关闭", null)
                .show();
        });
    }

    private static void safely(Activity activity, Runnable action) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            action.run();
        } catch (RuntimeException error) {
            Log.w("BaiduMapDev", "Preview unavailable: " + error.getClass().getSimpleName());
        }
    }
}
