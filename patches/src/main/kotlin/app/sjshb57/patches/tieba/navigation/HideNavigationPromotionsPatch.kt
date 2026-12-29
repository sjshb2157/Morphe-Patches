package app.sjshb57.patches.tieba.navigation

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hideNavigationPromotionsPatch = patch(
    name = "Hide Navigation Promotions",
    description = "Hides timed promotional animations on the profile tab.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Navigation")

    execute {
        mutableClassDefBy("Lcom/baidu/tbadk/mainTab/MaintabBottomIndicator;").methods.single {
            it.name == "setLottieView" && it.hasString("sync_send_maintab_my_tab_lottie_url")
        }.returnEarly()
    }
}
