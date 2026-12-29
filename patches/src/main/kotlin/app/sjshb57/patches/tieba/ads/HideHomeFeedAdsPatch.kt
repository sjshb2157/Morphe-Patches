package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.HOME
import app.sjshb57.patches.tieba.clearFieldRead
import app.sjshb57.patches.tieba.readsObject
import app.sjshb57.patches.tieba.skipHomeThreadsWhen

@Suppress("unused")
val hideHomeFeedAdsPatch = patch(
    name = "Hide Home Feed Ads",
    description = "Hides ad threads, FunAd placeholders and banner ads in the home feed.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val parser = skipHomeThreadsWhen("getShowAdSubscript")
        mutableClassDefBy(parser.definingClass).methods.single {
            it.returnType == "Z" && it.parameterTypes == listOf(HOME) &&
                it.readsObject("$HOME->show_adsense:Ljava/lang/Integer;")
        }.returnEarly(false)

        // Only skip the ad list. The same response also carries forum and topic cards.
        val ads = "Ltbclient/BannerList;->app:Ljava/util/List;"
        classDefByStrings("has_requested_new_user_guide").flatMap { it.methods }.single {
            it.returnType == "Ljava/util/List;" && it.parameterTypes == listOf(HOME) && it.readsObject(ads)
        }.getMutableMethod().clearFieldRead(ads)
    }
}
