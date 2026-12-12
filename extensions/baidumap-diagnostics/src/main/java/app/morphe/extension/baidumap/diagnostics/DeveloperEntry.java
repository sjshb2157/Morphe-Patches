package app.morphe.extension.baidumap.diagnostics;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.widget.Button;
import android.widget.ExpandableListView;

public final class DeveloperEntry {
    private static final String TAG = "BaiduMapDev";
    private DeveloperEntry() {}

    public static void attach(ExpandableListView list, Activity activity) {
        if (list == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            // The original settings page has one footer and no adapter at this point.
            if (list.getExpandableListAdapter() != null || list.getFooterViewsCount() != 1) return;
            Button entry = new Button(activity);
            entry.setText("开发者选项（测试）");
            entry.setAllCaps(false);
            entry.setOnClickListener(view -> show(activity));
            list.addFooterView(entry, null, false);
        } catch (RuntimeException error) {
            Log.w(TAG, "Entry unavailable: " + error.getClass().getSimpleName());
        }
    }

    private static void show(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            new AlertDialog.Builder(activity)
                .setTitle("开发者选项")
                .setMessage(report(activity))
                .setNeutralButton("卡片规则预览", (dialog, which) -> MineCardPreview.show(activity))
                .setPositiveButton("关闭", null)
                .show();
        } catch (RuntimeException error) {
            Log.w(TAG, "Dialog unavailable: " + error.getClass().getSimpleName());
        }
    }

    private static String report(Activity activity) {
        String version = "未知";
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            version = info.versionName + " (" + info.versionCode + ")";
        } catch (PackageManager.NameNotFoundException ignored) {}
        return "宿主版本：" + version + "\nAndroid API：" + Build.VERSION.SDK_INT
            + "\n\n入口状态：已打开。\n个人页面卡片规则：可在离线预览中测试；实际效果以所选补丁和真机验收为准。"
            + "\n\n推荐验收：横幅、天天领钱、金融、热门活动、热门语音、导航车标、运动、全民共建、运营推广、客服中心。"
            + "\n我的车默认保留。\n检查留白、刷新、重进及正常点击。"
            + "\n\n此入口仅用于诊断和离线预览，不修改业务数据或应用设置。";
    }
}
