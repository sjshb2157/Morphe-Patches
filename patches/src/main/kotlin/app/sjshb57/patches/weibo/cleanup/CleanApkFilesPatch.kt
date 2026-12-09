package app.sjshb57.patches.weibo.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanWeiboApkFilesPatch = patch(
    name = "Clean APK Files",
    description = "Removes selected auxiliary files from the APK root. May affect some features.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Cleanup")

    finalize {
        listOf(
            "agconnect-core.properties",
            "androidsupportmultidexversion.txt",
            "DebugProbesKt.bin",
            "kotlin-tooling-metadata.json"
        ).forEach { deleteResource(it) }
    }
}
