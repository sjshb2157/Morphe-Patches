package app.sjshb57.patches.tieba.profile

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.clearResponseFields

@Suppress("unused")
val hideProfileBannersPatch = patch(
    name = "Hide Profile Banners",
    description = "Hides profile banners while keeping the membership header.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Profile")

    execute {
        clearResponseFields("Profile/DataRes", "banner")
    }
}

@Suppress("unused")
val hideProfileWalletPatch = patch(
    name = "Hide Profile Wallet",
    description = "Hides wallet and loan offers on the profile tab.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Profile")

    execute {
        clearResponseFields("Profile/DataRes", "finance_tab", "namoaixud_entry")
    }
}
