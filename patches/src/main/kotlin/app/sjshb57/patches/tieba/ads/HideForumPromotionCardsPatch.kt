package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideForumPromotionCardsPatch = patch(
    name = "Hide Forum Promotion Cards",
    description = "Hides promotional cards between forum albums on the forum tab.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        hideWebPromotions(
            "hybrid-main-forumtab/mainPage",
            ".forum-album-wrapper>.item-forum:has(>.operational-card-wrapper)" +
                "{height:0!important;min-height:0!important;margin:0!important;overflow:hidden;visibility:hidden}"
        )
    }
}
