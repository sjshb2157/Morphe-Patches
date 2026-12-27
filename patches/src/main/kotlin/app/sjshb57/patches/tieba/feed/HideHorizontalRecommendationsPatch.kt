package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.readsObject

@Suppress("unused")
val hideHorizontalRecommendationsPatch = patch(
    name = "Hide Horizontal Recommendations",
    description = "Hides horizontal strips of vertical recommendation cards in feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        val layout = "Ltbclient/LayoutFactory;"
        val sideway = "Ltbclient/SidewayLayout;"
        val field = "$layout->sideway_vertical:$sideway"
        val factory = mutableClassDefBy { candidate ->
            candidate.superclass == "Lcom/baidu/tieba/feed/data/factory/BaseSidewayDataFactory;" &&
                candidate.methods.any { it.readsObject(field) }
        }
        factory.methods.single {
            it.parameterTypes == listOf(layout) && it.returnType == sideway && it.readsObject(field)
        }.returnEarly(null)
    }
}
