package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString

@Suppress("unused")
val disableAdStatisticsPatch = patch(
    name = "Disable Ad Statistics",
    description = "Disables FunAd request, impression, click and splash skip records.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        mutableClassDefBy("Lcom/baidu/tbadk/switchs/FunAdServerRecordSwitch;").methods.single {
            it.name == "isOpen" && it.returnType == "Z" && it.hasString("pref_key_fun_ad_server_record_enable")
        }.returnEarly(false)
        val records = mutableClassDefBy("Lcom/baidu/tieba/funAd/http/FunAdRecordHttpMessage;")
        for (name in listOf("uploadRequestRecord", "uploadShowOrClickRecord", "uploadSplashSkipRecord")) {
            records.methods.single { it.name == name && it.returnType == "V" }.returnEarly()
        }
    }
}
