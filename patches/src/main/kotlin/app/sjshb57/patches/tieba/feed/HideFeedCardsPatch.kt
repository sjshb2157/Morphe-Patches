package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.skipCardTypes

@Suppress("unused")
val hideHotTopicCardsPatch = feedCardPatch(
    "Hide Hot Topic Cards",
    "Hides trending and hot topic cards in feeds.",
    "hot_topic_card", "hot_card"
)

@Suppress("unused")
val hideDiscussionCardsPatch = feedCardPatch(
    "Hide Discussion Cards",
    "Hides discussion recommendation cards in feeds.",
    "discuss_card"
)

private fun feedCardPatch(name: String, description: String, vararg layouts: String) =
    patch(name = name, description = description, default = false) {
        compatibleWith(AppCompatibilities.BAIDU_TIEBA)
        category("Feed")

        execute {
            val factory = classDefByStrings("BaseTemplateDataFactory").single()
            mutableClassDefBy(factory).methods.single {
                it.parameterTypes == listOf("Ltbclient/LayoutFactory;", "Ljava/util/Map;") &&
                    it.hasString("BaseTemplateDataFactory")
            }.skipCardTypes("layout", *layouts)
        }
    }
