package app.sjshb57.patches.geometrydashsubzero.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanAdvertisingResourcesPatch = patch(
    name = "Clean Advertising Resources",
    description = "Removes selected advertising assets and the AppLovin native crash reporter. May affect SDK initialization.",
    default = false
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO)
    category("Cleanup")

    finalize {
        val directories = setOf(
            "assets/ad-viewer/",
            "assets/audience_network/",
            "assets/bm_networks/",
            "assets/iads/",
        )
        listApkEntries().filter { path ->
            path == "lib/arm64-v8a/libapplovin-native-crash-reporter.so" ||
                directories.any { path.startsWith(it) }
        }.forEach { deleteResource(it) }
    }
}
