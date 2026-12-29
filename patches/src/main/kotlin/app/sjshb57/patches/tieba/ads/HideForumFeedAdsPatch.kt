package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearResponseFields
import app.sjshb57.patches.tieba.disableAdTest

@Suppress("unused")
val hideForumFeedAdsPatch = patch(
    name = "Hide Forum Feed Ads",
    description = "Hides mixed ads and FunAd placements in forums while keeping pinned threads.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        disableAdTest("isFrsFunAdSdkTest")
        clearResponseFields("FrsPage/DataRes", "ad_mix_list")
    }
}
