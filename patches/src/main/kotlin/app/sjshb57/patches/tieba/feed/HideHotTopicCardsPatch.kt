package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearResponseFields

@Suppress("unused")
val hideHotTopicCardsPatch = patch(
    name = "Hide Hot Topic Cards",
    description = "Hides recommended topic cards in feeds and banners.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        clearResponseFields("Personalized/DataRes", "card_topic")
        clearResponseFields("BannerList", "hot_topic")
    }
}
