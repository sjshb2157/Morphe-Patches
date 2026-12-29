package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearResponseFields
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideVideoFeedAdsPatch = patch(
    name = "Hide Video Feed Ads",
    description = "Hides vertical video ads and ad recommendations below posts.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        mutableClassDefBy("Lcom/baidu/tbadk/switchs/VideoMiddleAdSwitch;").methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.hasString("video_bear_flow_switch")
        }.returnEarly(false)
        clearResponseFields("BannerList", "video_recommend_ad")
    }
}
