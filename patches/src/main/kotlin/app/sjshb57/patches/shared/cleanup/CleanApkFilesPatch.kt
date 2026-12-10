package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanApkFilesPatch = patch(
    name = "Clean APK Files",
    description = "Removes selected auxiliary files from the APK root. May affect some features.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC, AppCompatibilities.WEIBO_INTL, AppCompatibilities.NEAT_READER, AppCompatibilities.BATTERY_GURU, AppCompatibilities.VOMIC)
    category("Cleanup")

    finalize {
        val entries = listApkEntries().toSet()
        listOf(
            "account.proto",
            "ads-mobile-sdk.properties",
            "age-signals.properties",
            "agconnect-core.properties",
            "androidsupportmultidexversion.txt",
            "billing-ktx.properties",
            "billing.properties",
            "client_analytics.proto",
            "core-common.properties",
            "cronet-api.properties",
            "cronet-common.properties",
            "cronet-fallback.properties",
            "cronet-shared.properties",
            "cronet.properties",
            "DebugProbesKt.bin",
            "firebase-analytics.properties",
            "firebase-encoders-proto.properties",
            "firebase-encoders.properties",
            "firebase-measurement-connector.properties",
            "googleid.properties",
            "hsdp.properties",
            "httpengine-native-provider.properties",
            "kotlin-tooling-metadata.json",
            "play-services-ads-identifier.properties",
            "play-services-appset.properties",
            "play-services-auth-api-phone.properties",
            "play-services-auth-base.properties",
            "play-services-auth.properties",
            "play-services-base.properties",
            "play-services-basement.properties",
            "play-services-cronet.properties",
            "play-services-fido.properties",
            "play-services-location.properties",
            "play-services-measurement-api.properties",
            "play-services-measurement-base.properties",
            "play-services-measurement-impl.properties",
            "play-services-measurement-sdk-api.properties",
            "play-services-measurement-sdk.properties",
            "play-services-measurement.properties",
            "play-services-places-placereport.properties",
            "play-services-stats.properties",
            "play-services-tasks.properties",
            "play-services-wearable.properties",
            "review-ktx.properties",
            "review.properties",
            "stamp-cert-sha256",
            "user-messaging-platform.properties",
        ).filter { it in entries }.forEach { deleteResource(it) }
    }
}
