package app.sjshb57.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object AppCompatibilities {
    val MI_MUSIC = Compatibility(
        name = "小米音乐",
        packageName = "com.miui.player",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "4.41.1.22-R", versionCode = 4410122),
        ),
    )
}
