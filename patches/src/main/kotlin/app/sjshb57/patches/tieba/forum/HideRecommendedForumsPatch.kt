package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideRecommendedForumsPatch = patch(
    name = "Hide Recommended Forums",
    description = "Hides recommended forum cards in home and forum feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        val home = "Lcom/baidu/tieba/homepage/concern/data/RecommendBarCardModel;"
        mutableClassDefBy(home).methods.single {
            it.returnType == "Z" && it.parameterTypes == listOf("Ltbclient/DiscoverHotForum;", "I")
        }.returnEarly(false)

        val parser = "Lcom/baidu/tieba/forum/data/protobuf/BaseForumResParser;"
        mutableClassDefBy(parser).methods.single {
            it.returnType == "V" && it.hasString("recommend_forum") &&
                it.calls("Lcom/baidu/tieba/forum/strategy/RecommendForumShowStrategy;")
        }.returnEarly()
    }
}
