package app.sjshb57.patches.tieba.navigation

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideHomeLiveButtonPatch = patch(
    name = "Hide Home Live Button",
    description = "Hides the live button in the top-left corner of the home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Navigation")

    execute {
        mutableClassDefBy("Lcom/baidu/tieba/homepage/framework/indicator/FixedAppBarLayout;").methods.single {
            it.returnType == "V" && it.parameterTypes.isEmpty() && it.hasString("livesquare")
        }.returnEarly()
    }
}
