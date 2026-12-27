package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.skipCardTypes

@Suppress("unused")
val hideHotTopicCardsPatch = feedCardPatch(
    "Hide Hot Topic Cards",
    "Hides trending topics and hot thread cards in home and forum feeds.",
    "hot_topic_card", "hot_card"
) {
    mutableClassDefBy(classDefByStrings("HotCard").single()).methods.single {
        it.returnType == "Z" && it.parameterTypes == listOf("Ljava/util/List;") && it.hasString("HotCard")
    }.returnEarly(false)
}

@Suppress("unused")
val hideDiscussionCardsPatch = feedCardPatch(
    "Hide Discussion Cards",
    "Hides discussion recommendation cards in feeds.",
    "discuss_card"
)

@Suppress("unused")
val hideForumFeedbackCardsPatch = feedCardPatch(
    "Hide Forum Feedback Cards",
    "Hides forum moderation rating cards while keeping pinned threads.",
    "bawu_feedback_card"
)

private fun feedCardPatch(name: String, description: String, vararg layouts: String, extra: () -> Unit = {}) =
    patch(name = name, description = description, default = true) {
        compatibleWith(AppCompatibilities.BAIDU_TIEBA)
        category("Feed")

        execute {
            val factory = classDefByStrings("BaseTemplateDataFactory").single()
            mutableClassDefBy(factory).methods.single {
                it.parameterTypes == listOf("Ltbclient/LayoutFactory;", "Ljava/util/Map;") &&
                    it.hasString("BaseTemplateDataFactory")
            }.skipCardTypes("layout", *layouts)
            extra()
        }
    }
