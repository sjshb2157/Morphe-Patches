package app.sjshb57.patches.geometrydashsubzero.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val ORIGINAL_MAIN_ACTIVITY = "com.robtopx.geometryjumplite.GeometryDashLite"
private const val REPLACEMENT_MAIN_ACTIVITY = "com.robtopx.geometryjump.GeometryJump"

private val keptManifestTags = setOf(
    "uses-sdk",
    "supports-screens",
    "uses-feature",
    "application",
)

private val keptPermissions = setOf(
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.ACCESS_WIFI_STATE",
)

private val keptMetaData = setOf(
    "android.app.lib_name",
    "com.google.android.gms.games.APP_ID",
)

@Suppress("unused")
val replaceActivityPatch = patch(
    name = "Replace Activity",
    description = "Replaces the main activity and strips advertising and unused manifest declarations.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO)
    category("Ads")
    dependsOn(replaceDexPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            root.children.filter { child ->
                child.tag !in keptManifestTags &&
                    !(child.tag == "uses-permission" && child.attribute("android:name") in keptPermissions)
            }.forEach { it.remove() }

            val application = root.children("application").single()
            application.removeAttribute("android:name")
            application.removeAttribute("android:extractNativeLibs")
            application.removeAttribute("android:appComponentFactory")

            val mainActivity = application.children("activity").firstOrNull {
                val name = it.attribute("android:name")
                name == ORIGINAL_MAIN_ACTIVITY || name == REPLACEMENT_MAIN_ACTIVITY
            } ?: error("Missing main activity in AndroidManifest.xml")
            mainActivity.setAttribute("android:name", REPLACEMENT_MAIN_ACTIVITY)

            application.children.filter { child ->
                when (child.tag) {
                    "activity" -> child !== mainActivity
                    "meta-data" -> child.attribute("android:name") !in keptMetaData
                    else -> true
                }
            }.forEach { it.remove() }
        }
    }
}
