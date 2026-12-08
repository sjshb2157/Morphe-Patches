package app.sjshb57.patches.qqmusic.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanApkFilesPatch = patch(
    name = "Clean APK Files",
    description = "Removes selected auxiliary files from the APK root. May affect some features.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Cleanup")

    finalize {
        listOf(
            "account.proto",
            "androidsupportmultidexversion.txt",
            "DebugProbesKt.bin",
            "kotlin-tooling-metadata.json",
            "play-services-base.properties",
            "play-services-basement.properties",
            "play-services-tasks.properties",
            "play-services-wearable.properties"
        ).forEach { deleteResource(it) }
    }
}
