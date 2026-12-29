package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.disableAdTest
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val hidePostBannerAdsPatch = patch(
    name = "Hide Post Banner Ads",
    description = "Hides FunAd and cached banners above post replies.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        disableAdTest("isPbPageBannerFunAdSdkTest")
        val host = classDefByStrings("pb_show_app").single { owner ->
            owner.methods.any { it.hasString("pb_banner") }
        }
        // Cached banners and the initial response share this card factory.
        host.methods.single {
            it.parameterTypes == listOf("Ljava/util/ArrayList;", "I") &&
                it.calls("Lcom/baidu/tieba/pb/pb/main/PbModel;") &&
                it.calls("Lcom/baidu/tbadk/core/data/AdvertAppInfo;") && it.returnType.startsWith("L")
        }.getMutableMethod().returnEarly(null)
    }
}
