package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls

@Suppress("unused")
val hideHomeFloatingAdsPatch = patch(
    name = "Hide Home Floating Ads",
    description = "Hides the floating ad on the home feed without changing post pages.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        mutableClassDefBy("Lcom/baidu/tieba/homepage/personalize/PersonalizePageView;").methods.single {
            it.returnType == "Z" && it.parameterTypes.size == 1 &&
                it.calls("Lcom/baidu/tbadk/widget/RightFloatLayerView;") &&
                it.calls("Lcom/baidu/tbadk/widget/RightFloatLayerLottieView;")
        }.returnEarly(false)
    }
}
