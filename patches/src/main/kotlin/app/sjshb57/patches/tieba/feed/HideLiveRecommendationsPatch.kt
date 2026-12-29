package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearResponseFields
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.skipForumThreadsWhen
import app.sjshb57.patches.tieba.skipHomeThreadsWhen

@Suppress("unused")
val hideLiveRecommendationsPatch = patch(
    name = "Hide Live Recommendations",
    description = "Hides live recommendations in home and forum feeds and the image viewer.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        skipHomeThreadsWhen("isLiveThread")
        skipForumThreadsWhen("isLiveThread")
        clearResponseFields("Personalized/DataRes", "user_follow_live")
        clearResponseFields("FrsPage/DataRes", "ala_live_insert", "ala_stage_list")
        val images = classDefByStrings("recom_live_list").single { owner ->
            owner.methods.any { it.hasString("recom_ala_info") }
        }
        for (key in listOf("recom_live_list", "recom_ala_info")) {
            images.methods.single { it.hasString(key) && it.returnType == "V" }.getMutableMethod().returnEarly()
        }
    }
}
