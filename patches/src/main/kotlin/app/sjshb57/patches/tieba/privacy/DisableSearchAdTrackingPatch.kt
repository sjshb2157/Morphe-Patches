package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val disableSearchAdTrackingPatch = patch(
    name = "Disable Search Ad Tracking",
    description = "Stops the search ad bridge from sharing location and device identifiers.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        val bridges = classDefByStrings("getSearchAdCookie").filter { owner ->
            owner.methods.any { it.hasString("getSearchAdCookie") && it.returnType == "Z" }
        }
        check(bridges.isNotEmpty()) { "Missing search ad cookie bridge" }
        for (bridge in bridges) {
            mutableClassDefBy(bridge).methods.single {
                it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() &&
                    it.hasString("mercator_lat") && it.hasString("baiduid")
            }.returnEarly("{}")
        }
    }
}
