package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearResponseFields

@Suppress("unused")
val hideRecommendedForumsPatch = patch(
    name = "Hide Recommended Forums",
    description = "Hides recommended forum cards in home feeds and banners.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        clearResponseFields("Personalized/DataRes", "card_forum", "hot_recomforum")
        clearResponseFields("BannerList", "feed_forum")
    }
}
